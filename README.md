## SportTrack App – Popis aplikácie (SK)

### O aplikácii
SportTrack App je jednoduchá aplikácia na zaznamenávanie športových aktivít. Umožňuje rýchlo pridať, upraviť a spravovať záznamy o aktivitách ako beh, cyklistika či plávanie. Každý záznam obsahuje názov, miesto, trvanie a čas vytvorenia. Aplikácia umožňuje uložiť záznamy lokálne do zariadenia alebo vzdialene do cloudu.

### Hlavné funkcie
- **Pridať/Upraviť záznam**: vytvorte alebo upravte športovú aktivitu s názvom, miestom a trvaním.
- **Výber športu**: predvolený zoznam športov s možnosťou pridať vlastný a označiť obľúbené.
- **Filtrovanie**: zobrazenie všetkých záznamov alebo iba lokálnych či iba vzdialených.
- **Ukladanie**: voľba úložiska pri vytváraní záznamu (lokálne vs. cloud).
- **Mazanie**: odstránenie záznamu potiahnutím do strany s potvrdením.
- **Viacjazyčnosť**: aplikácia má lokalizované texty (EN, CS, SK, PL, UK). Predvolené názvy športov sú preložené.

### Úložiská dát
- **Lokálne (Local)**: dáta sa ukladajú do zariadenia pomocou Room (SQLite). Vhodné pre offline použitie.
- **Vzdialené (Remote/Cloud)**: dáta sa ukladajú do Firestore (ak je k dispozícii). Ak Firebase nie je dostupný, aplikácia použije bezpečnú in‑memory náhradu.

### Používanie
1. Na hlavnej obrazovke uvidíte zoznam vašich záznamov. Môžete ich filtrovať podľa zdroja.
2. Stlačte floating action button „+“ a vyplňte názov, miesto a trvanie. Vyberte šport zo zoznamu alebo napíšte vlastný názov.
3. Vyberte úložisko (pri vytváraní). Pri úprave sa úložisko zobrazuje len informačne.
4. Uložte záznam. Pri úspechu sa vrátite na zoznam.
5. Záznam zmažete potiahnutím doľava a potvrdením.

### Použité technológie
- **UI**: Jetpack Compose, Material 3
- **Architektúra**: ViewModel, MVI‑štýl práce so stavom (StateFlow), Hilt DI
- **Lokálne dáta**: Room
- **Cloud**: Firebase Firestore (s graceful fallbackom na in‑memory vzdialené úložisko)
- **Navigácia**: Navigation Compose

### Poznámky
- Pri ukladaní na cloud aplikácia používa časový limit, aby UI neostalo v stave „Ukladám“ príliš dlho pri problémovom pripojení.
- Pri úprave existujúceho záznamu je úložisko iba na čítanie (zamedzí sa nechcenému presunu medzi úložiskami).

### Licencia
Tento projekt je určený na ukážkové účely v rámci interview/technického zadania.


