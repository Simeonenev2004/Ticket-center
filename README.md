# Билетен център — курсов проект по ООП (JavaFX)

## Екип

| Име | Факултетен номер |
|-----|------------------|
| Симеон Енев | |
| Мария Стоянова | |

## Технологии

- Java 25
- JavaFX
- PostgreSQL
- JDBC (DAO)
- log4j2
- JUnit 5
- Maven

## База данни

### Инсталиране на PostgreSQL

Проектът използва PostgreSQL 18. Изтеглете и инсталирайте го от официалния сайт (https://www.postgresql.org/download/) или под Windows с:

```
winget install PostgreSQL.PostgreSQL.18
```

Инсталаторът добавя услугата `postgresql-x64-18` на порт 5432. Програмата `psql` се намира в:

```
C:\Program Files\PostgreSQL\18\bin\psql.exe
```

### Създаване на потребител и база

Влезте като `postgres`:

```
"C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres
```

и изпълнете:

```sql
CREATE USER ticket_user WITH PASSWORD 'ticket123';
CREATE DATABASE ticket_center OWNER ticket_user ENCODING 'UTF8';
```

### Създаване на таблиците и тестовите данни

От главната папка на проекта изпълнете:

```
"C:\Program Files\PostgreSQL\18\bin\psql.exe" -U ticket_user -d ticket_center -f src/main/resources/db/schema.sql
"C:\Program Files\PostgreSQL\18\bin\psql.exe" -U ticket_user -d ticket_center -f src/main/resources/db/data.sql
```

`schema.sql` изтрива и създава наново всички таблици, а `data.sql` ги попълва с тестови данни.

### Тестови акаунти

| Потребител | Парола | Роля |
|------------|--------|------|
| admin | admin123 | Администратор |
| org1 | org123 | Организатор |
| org2 | org123 | Организатор |
| dist1 | dist123 | Разпространител |
| dist2 | dist123 | Разпространител |
| dist3 | dist123 | Разпространител |

## Стартиране

1. Отворете проекта в IntelliJ IDEA като Maven проект.
2. Пуснете приложението по един от двата начина:
   - Maven → Plugins → javafx → `javafx:run`
   - Run на класа `ticketcenter.Main`
