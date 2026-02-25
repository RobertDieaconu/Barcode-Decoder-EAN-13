# Barcode Decoder – EAN-13

**Autor:** Dieaconu Robert Cristian  
**Grupă:** 324CD  
**ID:** 853457

---

## Descriere

Proiect Scala 3 care implementează un decodor de coduri de bare **EAN-13** pornind de la imagini color în format **PPM (P6)**. Pipeline-ul de procesare transformă imaginile color în alb-negru, extrage rândurile relevante și aplică algoritmi de potrivire bazați pe run-length encoding pentru a identifica cele 13 cifre ale codului de bare.

---

## Structura proiectului

```
src/
├── main/scala/
│   ├── Types.scala       – tipuri de date (PPMImage, PGMImage, PBMImage, Bit, Parity, RGB)
│   ├── Parser.scala      – citire și parsare fișiere PPM binare (header P6)
│   ├── Convertor.scala   – conversii PPM → PGM (greyscale) → PBM (alb-negru)
│   ├── Decoder.scala     – logica de decodare EAN-13
│   ├── Main.scala        – pipeline principal (readBarcodes)
│   └── MyBarcodes.scala  – punct de intrare pentru rulare cu foldere personalizate
└── test/scala/
    └── Test.scala        – suite de teste ScalaTest (100 puncte)
```

---

## Pipeline de procesare

```
Imagine PPM (color)
      │
      ▼
  Parser.scala
  (parsare P6 binar → PPMImage)
      │
      ▼
  Convertor.toGreyScale
  (luminanță: 0.3·R + 0.59·G + 0.11·B → PGMImage)
      │
      ▼
  Convertor.toBlackAndWhite
  (prag per cadran → PBMImage)
      │
      ▼
  Decoder.checkRow / solve
  (run-length encoding, RatioInt, potrivire pattern EAN-13 → String)
```

---

## Module principale

### `Types.scala`
Definește tipurile de bază:
- `RGB`, `PPMImage`, `PGMImage`, `PBMImage` – reprezentarea imaginilor
- `Bit` (`Zero` / `One`), `Parity` (`Odd` / `Even` / `NoParity`)

### `Parser.scala`
Citește fișiere `.ppm` binare (format P6) și le parsează în structura `PPMImage`.

### `Convertor.scala`
- `toGreyScale` – conversia fiecărui pixel RGB la nivel de gri prin formula de luminanță
- `toBlackAndWhite` – aplicarea unui prag de binarizare calculat independent pe fiecare dintre cele 4 cadrane ale imaginii
- `createPGMFile` / `createPBMFile` – scriere fișiere procesate pe disc

### `Decoder.scala`
Implementează decodarea EAN-13 în mai mulți pași:
1. **Bit & complement** – conversia valorilor `0/1` și `Char` în tipul `Bit`
2. **Codificări L / R / G** – listele de pattern-uri binare pentru cifrele 0–9
3. **`group` / `runLength`** – gruparea valorilor consecutive și calculul lungimilor de rulare
4. **`RatioInt`** – tip de date pentru aritmetică rațională exactă (+, -, *, /, comparare)
5. **`scaleToOne` / `scaledRunLength`** – normalizarea run-length la proporții din total
6. **`distance`** – distanța Manhattan între două codificări scalate
7. **`bestLeft` / `bestRight`** – potrivirea optimă a unui grup de biți cu cifrele EAN-13
8. **`findLast12Digits`** – extragerea celor 12 cifre din dreapta codului
9. **`firstDigit`** – determinarea primei cifre din schema de paritate
10. **`checkDigit` / `verifyCode`** – verificarea sumei de control EAN-13
11. **`solve`** – decodarea completă a unui rând de pixeli

---

## Rulare

### Cerințe
- **Scala 3.3.5**
- **sbt**

### Compilare și teste
```bash
sbt test
```

### Decodare imagini proprii
Plasează imaginile `.ppm` în folderul `MyBarcodesInput/` (relativ la rădăcina proiectului), apoi rulează:

```bash
sbt run
```

Rezultatele vor fi afișate în consolă și imaginile procesate (alb-negru `.pbm`) vor fi salvate în `MyBarcodesOutput/`.

> Folderele de intrare/ieșire pot fi modificate în `MyBarcodes.scala`.

---

## Dependențe

| Librărie | Versiune | Scop |
|----------|----------|------|
| Scala | 3.3.5 | Limbaj |
| ScalaTest | 3.2.19 | Testare |

---

## Formate de imagini suportate

| Format | Header | Descriere |
|--------|--------|-----------|
| PPM | P6 | Imagine color binară (input) |
| PGM | P2 | Imagine greyscale (intermediar) |
| PBM | P1 | Imagine alb-negru (procesată) |
