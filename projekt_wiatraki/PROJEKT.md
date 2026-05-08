## 1. Niemutowalność SensorReading
   Klasa SensorReading została zaprojektowana jako niemutowalna — wszystkie pola są oznaczone jako final, a dostęp do nich odbywa się wyłącznie przez gettery. Brak setterów uniemożliwia zmianę stanu obiektu po jego utworzeniu.
   
   Zapewnia to:
   1. Bezpieczeństwo danych;
   2. Brak efektów ubocznych;
   3. Przewidywalność działania programu.
---
## 2. Atak na niezmiennik bez kopii obronnej getSensors()
   Zwrócenie oryginalnej tablicy umożliwiłoby jej modyfikację z zewnątrz. To narusza enkapsulację i może prowadzić do błędów.
   Dlatego zastosowano kopię obronną.
---
## 3. Nowy/istniejący obiekt w filterBy()
   Metody filtrujące w klasie WindFarm zwracają nowy obiekt, zamiast modyfikować istniejący.
   
   Dzięki temu:
   1. Oryginalne dane pozostają nienaruszone;
   2. Można wykonywać wiele filtrów niezależnie;
   3. Unika się efektów ubocznych.
---
## 4.  Statyczne/instancyjne metody FarmAnalytics
   Metody w FarmAnalytics są instancyjne, ponieważ operują na konkretnym obiekcie WindFarm, przekazanym w konstruktorze.
   Metody statyczne stosuje się wtedy, gdy nie zależą od stanu obiektu.
---
## 5. Struktura danych dla grupowania vs HashMap
   HashMap zapewnia:
   1. Szybki dostęp, dodawanie i usuwanie danych;
   2. Wygodne zliczanie wartości;
   3. Prostą strukturę klucz → wartość;
---
## 6. ComputePowerOutput() zwraca -1.0 vs wyjątek
   Brak sensora POWER nie jest błędem krytycznym, dlatego metoda zwraca wartość -1.0 jako sygnał braku danych.

---
## 7. 4 scenariusze graniczne
   1. Brak sensora POWER → metoda zwraca -1.0;
   2. Pusta lista logów → metody zwracają wartości domyślne (0 lub null);
   3. Niepoprawne dane wejściowe → użytkownik proszony o ponowne wprowadzenie;
   4. Brak wyników po filtrowaniu → zwracany pusty obiekt WindFarm;
---