/**********************************************************************
  MachineLink - Étape 3 : Wi-Fi + Firebase Realtime Database
  Carte : ESP32 Wrover  |  Moniteur série : 115200
  Bibliothèque : "Firebase Arduino Client Library for ESP8266 and ESP32" (Mobizt)
  

  Base de données :
    /machines/<id>/etat           <- écrit par l'ESP32 (toutes les 5 s, ou tout de suite si changement)
    /machines/<id>/mesures        <- écrit par l'ESP32 (1 mesure par minute)
    /machines/<id>/journalAlertes <- écrit par l'ESP32 (1 entrée par alerte)
    /machines/<id>/commande       -> lu par l'ESP32 (toutes les 2 s) : mode, refroidir
    /machines/<id>/seuils         -> lu par l'ESP32 (toutes les 10 s) : tempMax, niveauBas
  La logique locale (alertes, vanne) marche même sans Wi-Fi.
  Commandes série (toujours disponibles) : a / m / r / s
**********************************************************************/
#include <WiFi.h>
#include <time.h>
#include <ESP32Servo.h>
#include <Firebase_ESP_Client.h>
#include <addons/TokenHelper.h>   // affiche l'état du jeton d'authentification
#include "secrets.h"

// ---------- Broches ----------
const int PIN_POT   = 34;
const int PIN_TRIG  = 13;
const int PIN_ECHO  = 14;
const int PIN_SERVO = 15;
const int PIN_LED   = 2;

// ---------- Réglages ----------
const float TEMP_POT_MIN = 5.0;   // potentiomètre (simule la température)
const float TEMP_POT_MAX = 35.0;
const float DIST_PLEIN_CM = 5.0;
const float DIST_VIDE_CM  = 30.0;
const int ANGLE_FERME  = 0;
const int ANGLE_OUVERT = 90;

// Seuils : valeurs par défaut, remplacées par ceux de la base une fois lus
float seuilTempMax   = 22.0;
float seuilNiveauBas = 20.0;
float seuilMontee    = 2.0;
const float HYSTERESIS_TEMP = 1.0;
const float HYSTERESIS_NIVEAU = 5.0;

// ---------- État de la machine ----------
enum Mode { MODE_AUTO, MODE_MANUEL };
Mode mode = MODE_AUTO;
bool refroidirManuel = false;
bool vanneOuverte = false;

float temperature = NAN;
float niveau = NAN;
int echecsNiveau = 0;

bool tempHaute = false;
bool niveauBas = false;
bool monteeRapide = false;

const int TAILLE_HISTO = 12;
float histo[TAILLE_HISTO];
int idxHisto = 0;
int nbHisto = 0;

// ---------- Réseau ----------
FirebaseData fbdo;
FirebaseAuth auth;
FirebaseConfig config;
bool wifiConnecte = false;
bool firebaseDemarre = false;
bool noeudsInitialises = false;
int dernierEtatPublie = -1;      // résumé des états publiés (pour publier dès qu'il change)

Servo servo;
unsigned long tMesure = 0, tHisto = 0, tPublie = 0, tCommande = 0, tSeuils = 0;
unsigned long tMesureFb = 0;     // AJOUT : horloge de l'historique des mesures

// AJOUT : déclaration avancée (utilisée avant sa définition)
void publierAlerte(const char* type);

// ================= Lectures =================
int lireMoyenne(int pin, int n = 16) {
  long somme = 0;
  for (int i = 0; i < n; i++) {
    somme += analogRead(pin);
    delayMicroseconds(200);
  }
  return somme / n;
}

float lireDistanceCm() {
  digitalWrite(PIN_TRIG, LOW);
  delayMicroseconds(2);
  digitalWrite(PIN_TRIG, HIGH);
  delayMicroseconds(10);
  digitalWrite(PIN_TRIG, LOW);
  unsigned long us = pulseIn(PIN_ECHO, HIGH, 25000);
  if (us == 0) return -1;
  return us * 0.0343f / 2.0f;
}

// Le potentiomètre simule la température : 0 -> 5 °C, 4095 -> 35 °C
float lireTemperatureBrute() {
  int adc = lireMoyenne(PIN_POT);
  return TEMP_POT_MIN + (TEMP_POT_MAX - TEMP_POT_MIN) * adc / 4095.0f;
}

// ================= Logique (identique à l'étape 2) =================
void evenement(const char* texte) {
  Serial.printf("*** %s\n", texte);
}

void mesurer() {
  float brute = lireTemperatureBrute();
  temperature = isnan(temperature) ? brute : temperature * 0.7f + brute * 0.3f;

  float d = lireDistanceCm();
  if (d < 0) {
    echecsNiveau++;
  } else {
    echecsNiveau = 0;
    float pct = (DIST_VIDE_CM - d) / (DIST_VIDE_CM - DIST_PLEIN_CM) * 100.0f;
    pct = constrain(pct, 0.0f, 100.0f);
    niveau = isnan(niveau) ? pct : niveau * 0.5f + pct * 0.5f;
  }
}

void majMontee() {
  if (isnan(temperature)) return;
  if (nbHisto == TAILLE_HISTO) {
    float ancien = histo[idxHisto];
    bool nouveau = (temperature - ancien) > seuilMontee;
    if (nouveau && !monteeRapide) {
      evenement("ALERTE : montee rapide de temperature");
      publierAlerte("MONTEE_RAPIDE");            // AJOUT
    }
    monteeRapide = nouveau;
  }
  histo[idxHisto] = temperature;
  idxHisto = (idxHisto + 1) % TAILLE_HISTO;
  if (nbHisto < TAILLE_HISTO) nbHisto++;
}

void majAlertes() {
  if (!isnan(temperature)) {
    if (!tempHaute && temperature > seuilTempMax) {
      tempHaute = true;
      evenement("ALERTE : temperature trop haute");
      publierAlerte("TEMPERATURE_HAUTE");        // AJOUT
    } else if (tempHaute && temperature < seuilTempMax - HYSTERESIS_TEMP) {
      tempHaute = false;
      evenement("Temperature revenue dans la plage");
    }
  }
  if (!isnan(niveau)) {
    if (!niveauBas && niveau < seuilNiveauBas) {
      niveauBas = true;
      evenement("ALERTE : niveau trop bas");
      publierAlerte("NIVEAU_BAS");               // AJOUT
    } else if (niveauBas && niveau > seuilNiveauBas + HYSTERESIS_NIVEAU) {
      niveauBas = false;
      evenement("Niveau revenu normal");
    }
  }
}

void majVanne() {
  bool voulue = (mode == MODE_AUTO) ? tempHaute : refroidirManuel;
  if (voulue != vanneOuverte) {
    vanneOuverte = voulue;
    servo.write(vanneOuverte ? ANGLE_OUVERT : ANGLE_FERME);
    evenement(vanneOuverte ? "Vanne OUVERTE (refroidissement)" : "Vanne FERMEE");
  }
}

void lireCommandesSerie() {
  while (Serial.available()) {
    char c = Serial.read();
    if (c == 'a') { mode = MODE_AUTO; evenement("Mode AUTO"); }
    if (c == 'm') { mode = MODE_MANUEL; evenement("Mode MANUEL"); }
    if (c == 'r') { refroidirManuel = true;  evenement("Commande : Refroidir"); }
    if (c == 's') { refroidirManuel = false; evenement("Commande : Stop refroidissement"); }
  }
}

// ================= Réseau =================
String chemin(const char* sousChemin) {
  return String("/machines/") + MACHINE_ID + "/" + sousChemin;
}

void demarrerFirebase() {
  config.api_key = API_KEY;
  config.database_url = DATABASE_URL;
  auth.user.email = USER_EMAIL;
  auth.user.password = USER_PASSWORD;
  config.token_status_callback = tokenStatusCallback;
  Firebase.begin(&config, &auth);
  firebaseDemarre = true;
  Serial.println("Firebase : connexion en cours...");
}

// Appelée à chaque tour de loop : ne bloque jamais si le Wi-Fi est absent
void gererWifi() {
  if (WiFi.status() == WL_CONNECTED) {
    if (!wifiConnecte) {
      wifiConnecte = true;
      Serial.printf("Wi-Fi OK, IP : %s\n", WiFi.localIP().toString().c_str());
      configTime(0, 0, "pool.ntp.org");   // l'heure sert à l'horodatage "maj"
    }
    if (!firebaseDemarre) demarrerFirebase();
  } else if (wifiConnecte) {
    wifiConnecte = false;
    evenement("Wi-Fi perdu (la logique locale continue)");
  }
}

bool reseauPret() {
  return wifiConnecte && firebaseDemarre && Firebase.ready();
}

// Au premier démarrage : remet la commande à "auto" et crée les seuils s'ils n'existent pas
void initialiserNoeuds() {
  FirebaseJson commande;
  commande.set("mode", "auto");
  commande.set("refroidir", false);
  if (!Firebase.RTDB.setJSON(&fbdo, chemin("commande"), &commande)) {
    Serial.printf("Init commande : %s\n", fbdo.errorReason().c_str());
    return;   // on réessaiera au prochain tour
  }
  if (!Firebase.RTDB.getFloat(&fbdo, chemin("seuils/tempMax")) && fbdo.dataType() == "null") {
    FirebaseJson seuils;
    seuils.set("tempMax", seuilTempMax);
    seuils.set("niveauBas", seuilNiveauBas);
    Firebase.RTDB.setJSON(&fbdo, chemin("seuils"), &seuils);
    evenement("Seuils par defaut crees dans la base");
  }
  noeudsInitialises = true;
  Serial.println("Firebase : pret");
}

// Un résumé numérique de tout ce qui doit être publié immédiatement quand ça change
int resumeEtat() {
  return (tempHaute ? 1 : 0) | (niveauBas ? 2 : 0) | (monteeRapide ? 4 : 0) |
         (vanneOuverte ? 8 : 0) | (mode == MODE_MANUEL ? 16 : 0);
}

void publierEtat() {
  FirebaseJson json;
  if (!isnan(temperature)) json.set("temperature", roundf(temperature * 10.0f) / 10.0f);
  if (!isnan(niveau)) json.set("niveau", (int)roundf(niveau));
  json.set("niveauCapteurOk", echecsNiveau < 5);
  json.set("vanneOuverte", vanneOuverte);
  json.set("mode", mode == MODE_AUTO ? "auto" : "manuel");
  json.set("alertes/tempHaute", tempHaute);
  json.set("alertes/niveauBas", niveauBas);
  json.set("alertes/monteeRapide", monteeRapide);
  time_t maintenant = time(nullptr);
  if (maintenant > 1700000000) json.set("maj", (int)maintenant);   // secondes depuis 1970

  if (Firebase.RTDB.updateNode(&fbdo, chemin("etat"), &json)) {
    dernierEtatPublie = resumeEtat();
  } else {
    Serial.printf("Publication etat : %s\n", fbdo.errorReason().c_str());
  }
}

// AJOUT : une mesure par minute, clé = horodatage en secondes
void publierMesure() {
  time_t t = time(nullptr);
  if (t < 1700000000 || isnan(temperature) || isnan(niveau)) return;
  FirebaseJson j;
  j.set("temperature", roundf(temperature * 10.0f) / 10.0f);
  j.set("niveau", (int)roundf(niveau));
  String cle = String("mesures/") + String((long)t);
  if (!Firebase.RTDB.setJSON(&fbdo, chemin(cle.c_str()), &j)) {
    Serial.printf("Publication mesure : %s\n", fbdo.errorReason().c_str());
  }
}

// AJOUT : une entrée de journal par alerte déclenchée
void publierAlerte(const char* type) {
  time_t t = time(nullptr);
  if (!reseauPret() || t < 1700000000) return;
  FirebaseJson j;
  j.set("type", type);
  j.set("maj", (int)t);
  String cle = String("journalAlertes/") + String((long)t) + "_" + type;
  if (!Firebase.RTDB.setJSON(&fbdo, chemin(cle.c_str()), &j)) {
    Serial.printf("Publication alerte : %s\n", fbdo.errorReason().c_str());
  }
}

void lireCommande() {
  if (Firebase.RTDB.getString(&fbdo, chemin("commande/mode")) && fbdo.dataType() == "string") {
    String m = fbdo.stringData();
    if (m == "auto" && mode != MODE_AUTO) { mode = MODE_AUTO; evenement("Commande recue : mode AUTO"); }
    if (m == "manuel" && mode != MODE_MANUEL) { mode = MODE_MANUEL; evenement("Commande recue : mode MANUEL"); }
  }
  if (Firebase.RTDB.getBool(&fbdo, chemin("commande/refroidir")) && fbdo.dataType() == "boolean") {
    bool r = fbdo.boolData();
    if (r != refroidirManuel) {
      refroidirManuel = r;
      evenement(r ? "Commande recue : Refroidir" : "Commande recue : Stop refroidissement");
    }
  }
}

void lireSeuils() {
  if (Firebase.RTDB.getFloat(&fbdo, chemin("seuils/tempMax"))) {
    float v = fbdo.floatData();
    if (v > 0 && v < 60) seuilTempMax = v;        // on ignore une valeur absurde
  }
  if (Firebase.RTDB.getFloat(&fbdo, chemin("seuils/niveauBas"))) {
    float v = fbdo.floatData();
    if (v >= 0 && v <= 100) seuilNiveauBas = v;
  }
}

// ================= Programme =================
void setup() {
  Serial.begin(115200);
  pinMode(PIN_TRIG, OUTPUT);
  pinMode(PIN_ECHO, INPUT);
  pinMode(PIN_LED, OUTPUT);
  servo.setPeriodHertz(50);
  servo.attach(PIN_SERVO, 500, 2500);
  servo.write(ANGLE_FERME);

  WiFi.mode(WIFI_STA);
  WiFi.setAutoReconnect(true);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);   // non bloquant : la logique locale démarre tout de suite
  Serial.println("Etape 3 : demarrage (a / m / r / s)");
}

void loop() {
  lireCommandesSerie();
  gererWifi();
  unsigned long maintenant = millis();

  // --- Logique locale : indépendante du réseau ---
  if (maintenant - tMesure >= 1000) {
    tMesure = maintenant;
    mesurer();
    majAlertes();
    majVanne();
    Serial.printf("Temp=%.1f C | Niveau=%.0f %% | Vanne=%s | Mode=%s | T=%d N=%d M=%d | Wi-Fi=%s%s\n",
                  temperature, niveau,
                  vanneOuverte ? "OUVERTE" : "fermee",
                  mode == MODE_AUTO ? "AUTO" : "MANUEL",
                  tempHaute, niveauBas, monteeRapide,
                  wifiConnecte ? "oui" : "non",
                  echecsNiveau >= 5 ? " | CAPTEUR NIVEAU ?" : "");
  }
  if (maintenant - tHisto >= 5000) {
    tHisto = maintenant;
    majMontee();
  }
  bool alerte = tempHaute || niveauBas || monteeRapide;
  digitalWrite(PIN_LED, alerte && ((maintenant / 300) % 2));

  // --- Réseau : seulement si tout est prêt ---
  if (reseauPret()) {
    if (!noeudsInitialises) {
      initialiserNoeuds();
      return;
    }
    if (resumeEtat() != dernierEtatPublie || maintenant - tPublie >= 5000) {
      tPublie = maintenant;
      publierEtat();
    }
    if (maintenant - tCommande >= 2000) {
      tCommande = maintenant;
      lireCommande();
    }
    if (maintenant - tSeuils >= 10000) {
      tSeuils = maintenant;
      lireSeuils();
    }
    // AJOUT : historique des mesures, une par minute
    if (maintenant - tMesureFb >= 60000) {
      tMesureFb = maintenant;
      publierMesure();
    }
  }
}