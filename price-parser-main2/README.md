Price Parser - Парсер цен на товары

Описание проекта
Spring Boot приложение для автоматического сбора цен на товары из интернет-магазинов. Приложение работает в фоновом режиме, периодически обновляя базу данных с актуальными ценами.

Основные возможности



✅ Автоматический парсинг цен по расписанию
✅ Многопоточная обработка задач
✅ REST API для просмотра товаров
✅ Фильтрация товаров по цене
✅ In-memory база данных H2
✅ Веб-интерфейс для просмотра БД (H2 Console)



1. Быстрый старт
   Запуск приложения
   mvn spring-boot:run
   Приложение доступно по адресу: http://localhost:8080
2. Что доступно пользователю
   Основной эндпоинт - Просмотр товаров
   GET http://localhost:8080/products

-- Просмотр всех таблиц в базе
SHOW TABLES;

-- Выборка всех товаров с сортировкой по цене
SELECT * FROM PRODUCTS ORDER BY price DESC;

-- Поиск товаров в определенном ценовом диапазоне
SELECT * FROM PRODUCTS WHERE price BETWEEN 50 AND 5000;

-- Статистика по ценам
SELECT
COUNT(*) as total_products,
AVG(price) as average_price,
MIN(price) as min_price,
MAX(price) as max_price
FROM PRODUCTS;

-- Просмотр задач парсинга
SELECT * FROM SCAN_JOBS ORDER BY created_at DESC;


Фильтрация товаров по цене
GET http://localhost:8080/products/filtered?minPrice=50\&maxPrice=5000
Параметры:

minPrice - минимальная цена (опционально)
maxPrice - максимальная цена (опционально)
Пример:

# Все товары дороже 90 рублей

curl "http://localhost:8080/products/filtered?minPrice=90"

# Товары в диапазоне цен от 50 до 300 рублей

curl "http://localhost:8080/products/filtered?minPrice=50&maxPrice=5000"



3. Hабота с базой данных
   H2 Console
   http://localhost:8080/h2-console

Настройки подключения:

JDBC URL: jdbc:h2:mem:priceparserdb
User Name: user
Password: нет пароля, оставить так



Основные таблицы в базе данных
PRODUCTS - товары с ценами
SCAN_JOBS - задачи парсинга (для мониторинга)

4. Архитектура приложения
   Автоматический парсинг
   Приложение работает автономно - парсинг запускается автоматически по расписанию. Нет необходимости добавлять URL для парсинга.
Многопоточность
Парсинг выполняется в нескольких потоках одновременно
Обработка ошибок и повторные попытки
Технологический стек
Spring Boot 3 - основной фреймворк
H2 Database - in-memory база данных
JPA/Hibernate - работа с данными
ExecutorService - управление потоками
@Scheduled - планировщик задач



5. Работа:

   При старте приложения создаются демо-задачи парсинга
   По расписанию запускается фоновый парсинг магазинов
   Цены обновляются автоматически в базе данных
   Пользователи видят актуальные цены через REST API

6. Примеры использования:
   Просмотр всех товаров
   curl http://localhost:8080/products

   Поиск товаров по цене

   # Товары дешевле 50000 рублей

   curl "http://localhost:8080/products/filtered?maxPrice=50000"

   # Премиум товары (дороже 50 рублей)

   curl "http://localhost:8080/products/filtered?minPrice=50"

