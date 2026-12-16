# ferry-service-lab3-part1
Лабораторная работа №3, часть 1. Java и Maven, терминал оплаты билетов на паром.

## Структура проекта

```text
pom.xml
src/main/java/org/ferry/service/
├── Main.java
├── billing/    FerryTerminal
├── exception/  7 классов исключений
├── model/      FerryTicket, PassengerTicket, VehicleTicket, CarPlace, PromoCode
└── service/
    ├── NotificationService.java
    └── impl/
        ├── EmailNotification.java
        └── SmsNotification.java
```

## Сборка и запуск (JDK 17+, Maven)

```shell
mvn clean package
java -jar target/ferry-service-1.0.0.jar
```

В обоих терминалах ключом для поиска билета служит email. У каждого терминала свой реестр. В сценарии 1 Анна получает чек по электронной почте. В сценарии 8 Иван получает SMS. Второй аргумент processPaymentByEmail задаёт номер телефона для чека. Программа имитирует отправку в консоли.

Общий итог десяти сценариев – две успешные оплаты на сумму 3 334,50 руб.
