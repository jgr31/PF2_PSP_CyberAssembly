# CyberAssembly — PF2 PSP

Simulació multifil d'una fàbrica de vehicles elèctrics. Jordi Gelabert Rosselló.

## Execució
Requereix Java 17 o superior. Obre la carpeta com a projecte Ant a NetBeans i executa Run. També es pot executar des d'una terminal amb `java -jar dist/CyberAssembly.jar`. Per recompilar: `ant clean jar` (requereix Ant). Prem Enter a cada pregunta per acceptar els valors predeterminats.

## Arquitectura i sincronització
- `app.MainApp`: configura els recursos, reparteix exactament les bateries necessàries entre els AGVs, inicia els fils i espera amb `join()`. Si s'interromp, cancel·la i espera tots els fils.
- `concurrency.CentralSoldadura`: `Semaphore(N)` limita les places; un `ReentrantLock` protegeix l'assignació física i el comptador de robots crítics. L'adquisició del semàfor es fa només quan hi ha un permís disponible sota el mateix lock. Els robots alliberen l'estació en un `finally`.
- `concurrency.CintaTransportadora`: cua limitada amb `ReentrantLock` i condicions `cintaNoPlena` i `cintaNoBuida`. Els AGVs produeixen i els robots consumeixen. Les esperes són dins de bucles `while`.
- `concurrency.SupervisorCentral`: monitor amb `synchronized`, `wait()` dins d'un `while` i `notifyAll()` per gestionar l'alerta. El tauler de certificació utilitza `Semaphore(1)`.
- `tasks`: els robots i AGVs implementen `Runnable`. Els robots comproven l'alerta entre fases i cada 100 ms durant la soldadura; una operació ja iniciada pot acabar abans del següent punt de control. Els AGVs poden seguir subministrant durant l'alerta.
- `view.DashboardTask`: mostra estacions (true = ocupada), cinta, certificats, alerta i estat dels robots. Cada lectura és segura, però el conjunt no és una instantània atòmica.

## Extra A: prioritat
El darrer robot té un 5% de bateria i els altres un 80% (valors fixos per facilitar la demostració). Quan un robot crític espera una estació, els robots normals no poden adquirir-ne una fins que els crítics hagin estat atesos. No s'interromp una soldadura ja iniciada. No s'implementa l'extra B.

## Proves
- Configuració predeterminada: 3 estacions, 6 robots, 2 AGVs, cinta de 4 i 3 cotxes per robot. Resultat: 18/18 certificats, cinta buida i estacions lliures.
- Configuració 1 estació, 4 robots, 2 AGVs, cinta d'1 i 2 cotxes per robot. Resultat: 8/8 certificats, cinta buida i estacions lliures.

## Vídeo i lliurament
Mostra el codi dels tres recursos compartits, explica per què s'utilitza cada mecanisme, executa el programa amb els valors predeterminats i mostra l'alerta, la prioritat i el resum final. El vídeo ha de durar com a màxim 5 minuts. Puja el projecte a GitHub i inclou l'enllaç al PDF de lliurament amb el teu nom complet. Revisa la rúbrica externa abans de lliurar.
