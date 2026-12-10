Java Mini Market

## Pre-requisites
- JDK 21
- Maven 3.9

## Command

### To run the app:
```
mvn -q compile exec:java
```

### To test the app:
```
mvn test
```

### Before commit, run:
```
mvn clean verify
```

## Formula for Evaluate Sale

### Food: 
- tồn > 0 && hạn dùng < today → "khó bán".

### Crockery: 
- tồn > 50 && (ngày nhập kho đến today) > 10 → "bán chậm"

### Electronics:
- tồn < 3 → "bán được"

## Formula for VAT

### % VAT by category:
- Foot: 0.05
- Electronic: 0.10
- Crockery: 0.10

### VAT calculation:
```
giá trị tồn = giá × SL tồn  
Tiền VAT = giá trị tồn × Mức VAT (làm tròn HALF_UP)
```
