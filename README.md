# КиноПолка_3 🎬
Учебное Spring-приложение для работы с режиссёрами и их успешными фильмами.

### 1. Описание функционала

**Функциональность:**
- Журналирование изменений в базе данных через таблицу `audit_log`.
- Отправка уведомлений по электронной почте при определённых условиях.

### 2. Скриншоты

#### Операции с режиссёрами

- **Добавление нового режиссёра**  
  ![Добавление режиссёра](screenshots/create-director.jpg)

- **Редактирование режиссёра**  
  ![Редактирование режиссёра](screenshots/update-director.jpg)

- **Удаление режиссёра**  
  ![Удаление режиссёра](screenshots/delete-director.jpg)

#### JMS / уведомления / аудит

- **Письмо в MailHog (уведомление при удалении режиссёра)**  
  ![MailHog: уведомление при удалении](screenshots/mailhog_log.jpg)

- **Таблица `audit_log` в pgAdmin (журнал изменений)**  
  ![Таблица аудита](screenshots/audit-log.jpg)

- **Artemis Console: топик/address `entity.events` (MULTICAST)**  
  ![Artemis Console](screenshots/artemis_topic_creation.jpg)

## Как запустить приложение

1. **Запуск Docker контейнеров**:
    - Запустите **Artemis (JMS Broker)**:
      ```bash
      docker run -d --name artemis -p 61616:61616 -p 8161:8161 -e ARTEMIS_USER=admin -e ARTEMIS_PASSWORD=admin apache/activemq-artemis:latest
      ```
      Админка: [http://localhost:8161](http://localhost:8161) (логин: `admin`, пароль: `admin`).

    - Запустите **MailHog (для email уведомлений)**:
      ```bash
      docker run -d --name mailhog -p 1025:1025 -p 8025:8025 mailhog/mailhog
      ```
      Интерфейс: [http://localhost:8025](http://localhost:8025).
## Соответствие требованиям практической работы №4 

### Задание 1. Таблица журналирования
Добавлена таблица `audit_log`, в которую записываются изменения сущностей (CREATE/UPDATE/DELETE), имя сущности, идентификатор и описание изменения.

### Задание 2. Настройка JMS
Использован брокер ActiveMQ Artemis. Создан Topic (Address) `entity.events` с типом маршрутизации MULTICAST.

### Задание 3. Отправка сообщений об изменениях
При создании, обновлении и удалении режиссёров/фильмов приложение отправляет JMS-сообщение в `entity.events`.

### Задание 4. Получение сообщений и запись в audit_log
JMS-слушатель принимает сообщения, проверяет структуру и сохраняет запись в таблицу `audit_log`.

### Задание 5. Выбор условий уведомлений
Выбрано событие: удаление сущности (DELETE).

### Задание 6. Email-уведомления
Второй JMS-слушатель при событии DELETE отправляет уведомление на список адресов. Для тестирования используется MailHog.

### Задание 7. Интеграция и работоспособность
Artemis + приложение + PostgreSQL + MailHog работают вместе: изменения через UI/REST создают сообщения, пишутся в журнал и формируют уведомления.

2. **Запуск приложения**:
    - Откройте проект в вашей IDE (например, IntelliJ IDEA).
    - Запустите файл `KinopolkaApplication.java` как Spring Boot приложение.

3. **Проверьте функциональность**:
    - Используйте UI или **Postman** для тестирования API (POST/PUT/DELETE).
    - Проверьте **pgAdmin** для записей в таблице `audit_log`.
    - Проверьте **MailHog** для уведомлений.

## Соответствие требованиям практической работы №3 

### Задание 1. Сравнение JAX-RS и Spring REST, выбор технологии
Рассмотрены JAX-RS (Jersey/RESTEasy) и Spring REST (Spring MVC). Для данного проекта выбран **Spring REST**, так как приложение уже реализовано на Spring Boot/Spring MVC. REST-слой добавляется без смены стека и удобно интегрируется с существующими сервисами, репозиториями, валидацией и механизмами сериализации данных.

### Задание 2. Выбор приложения и проектирование REST API
В качестве основы выбрано приложение **КиноПолка** (предметная область: режиссёры и фильмы, PostgreSQL). Разработан REST API, предоставляющий доступ к данным и CRUD-операции. Реализованы ресурсы `/api/directors` и `/api/films`, а также маршрут фильмографии режиссёра `/api/directors/{id}/films`.

### Задание 3. Реализация API с поддержкой XML и JSON
REST API реализовано с использованием `@RestController`. Поддерживается работа как с **JSON**, так и с **XML** для входных и выходных данных. Формат ответа выбирается через content negotiation (в том числе параметром `?format=xml` / `?format=json`). Для внешнего API используются DTO (`dto.api`), чтобы не отдавать JPA-сущности напрямую.

### Задание 4. XSL-преобразование для XML-ответов (HTML в браузере)
Разработаны XSL-преобразования для XML-объектов, чтобы при открытии XML-эндпоинтов в браузере отображалась HTML-страница. XSL-файлы размещены в статической части веб-слоя: `src/main/resources/static/xsl/`. В XSL реализована навигация между списками сущностей и карточками объектов.

### Задание 5. Добавление xml-stylesheet в начало XML-ответов
В начало XML-ответов REST добавляется директива `xml-stylesheet`, указывающая на соответствующий XSL-файл. Благодаря этому браузер автоматически применяет XSL-преобразование и отображает XML как HTML.

### Задание 6. Интеграция и работоспособность
Приложение запускается и работает как единая система: REST-слой связан с базой данных PostgreSQL через сервисы и репозитории, CRUD-операции выполняются корректно. JSON-ответы проверяются через REST-клиент (например, Postman), XML-ответы отображаются в браузере в виде HTML за счёт XSL.

## Основные REST-эндпоинты (для проверки)

### Режиссёры
- `GET /api/directors`
- `GET /api/directors/{id}`
- `GET /api/directors/{id}/films`
- `POST /api/directors`
- `PUT /api/directors/{id}`
- `DELETE /api/directors/{id}`

### Фильмы
- `GET /api/films`
- `GET /api/films/{id}`
- `POST /api/films`
- `PUT /api/films/{id}`
- `DELETE /api/films/{id}`

### Примеры формата ответа
- XML: `http://localhost:8080/api/directors?format=xml`
- JSON: `http://localhost:8080/api/directors?format=json`

---

## Скриншоты работы 3

### XML + XSL в браузере
**Список режиссёров (XML → HTML через XSL)**
![Directors XML XSL](screenshots/api-directors-xml-xsl.jpg)

**Список фильмов (XML → HTML через XSL)**
![Films XML XSL](screenshots/api-films-xml-xsl.jpg)

### CRUD (Postman)
**Создание режиссёра (POST /api/directors)**
![POST create director](screenshots/postman-create-director.jpg)

**Обновление режиссёра (PUT /api/directors/{id})**
![PUT update director](screenshots/postman-update-director.jpg)

**Удаление режиссёра (DELETE /api/directors/{id})**
![DELETE director](screenshots/postman-delete-director.jpg)

---
## О проекте (общая информация)
**КиноПолка** — небольшой веб-сайт, где можно:
- добавлять режиссёров;
- добавлять фильмы и привязывать их к режиссёрам;
- редактировать и удалять данные;
- открывать **профиль режиссёра** с фильмографией (сортировка по рейтингу);
- отмечать «успешные» фильмы бейджем **Хит** (если рейтинг ≥ 8.0).

Проект сделан в рамках практической работы по Spring с типовой архитектурой:  
**данные → логика → представление**.
## Функциональность (CRUD)

### Режиссёры
- список режиссёров
- добавление / редактирование / удаление
- профиль режиссёра с фильмографией

### Фильмы
- список фильмов
- добавление / редактирование / удаление
- привязка фильма к режиссёру
- бейдж **Хит** для рейтинга ≥ 8.0

---

## Архитектура (3 слоя)

### 1) Слой данных
- `model/` — сущности `Director`, `Film` (JPA/Hibernate)
- `repository/` — `DirectorRepository`, `FilmRepository` (Spring Data JPA)

### 2) Бизнес-слой
- `service/` — `DirectorService`, `FilmService` (Spring Beans)

### 3) Слой представления
- `controller/` — Spring MVC контроллеры
- `resources/templates/` — Thymeleaf-шаблоны
- `resources/static/` — стили/картинки (тёмная тема, постеры на главной)

---

## Соответствие требованиям практической работы

**Задание 1. Модель и SQL**  
Выбрана предметная область «режиссёры и фильмы». Реализованы две сущности (`Director` и `Film`) с набором свойств и связью между ними. База данных PostgreSQL используется как хранилище данных, а наполнение выполняется через интерфейс сайта (добавление режиссёров и фильмов через формы).

**Задание 2. Слой данных (Java Beans + Hibernate)**  
Сущности оформлены как Java Beans и подготовлены для работы с Hibernate/JPA: используются аннотации `@Entity`, `@Table`, и связь `@ManyToOne` между фильмом и режиссёром.

**Задание 3. Бизнес-слой (Spring Beans)**  
Реализованы сервисы `DirectorService` и `FilmService`, которые содержат логику работы с данными и операции создания/редактирования/удаления.

**Задание 4. Слой представления (Spring MVC)**  
Реализованы контроллеры Spring MVC и страницы на Thymeleaf: списки, формы добавления/редактирования, профиль режиссёра с фильмографией.

**Задание 5. Интеграция и работоспособность**  
Приложение запускается и работает как единая система: подключение к PostgreSQL, добавление/редактирование/удаление данных через сайт, отображение результатов в интерфейсе.

---

## Технологии
- Java 17
- Spring Boot + Spring MVC
- Spring Data JPA (Hibernate)
- Thymeleaf
- PostgreSQL
- Maven

---

## Запуск проекта

### 1) Подготовь базу данных
В pgAdmin создай базу:
- `kinopolka`

### 2) Настрой подключение
Создай файл:  
`src/main/resources/application.properties`

Пример (пароль поставь свой):

Пример (пароль поставь свой):

<pre><code>
spring.datasource.url=jdbc:postgresql://localhost:5432/kinopolka
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.thymeleaf.cache=false
</code></pre>

---

## Интерфейс приложения

<b>Главная страница</b><br>
<img src="screenshots/home.jpg" alt="Главная" width="900"><br><br>

<b>Фильмы</b><br>
<img src="screenshots/films.jpg" alt="Фильмы" width="900"><br><br>

<b>Режиссёры</b><br>
<img src="screenshots/directors.jpg" alt="Режиссёры" width="900"><br><br>

<b>Добавление режиссёра</b><br>
<img src="screenshots/add-director.jpg" alt="Добавление режиссёра" width="900"><br><br>

<b>Добавление фильма</b><br>
<img src="screenshots/add-film.jpg" alt="Добавление фильма" width="900"><br><br>

<b>Фильмография (профиль режиссёра)</b><br>
<img src="screenshots/filmography.jpg" alt="Фильмография" width="900"><br><br>
