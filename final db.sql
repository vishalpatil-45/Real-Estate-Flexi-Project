-- DATABASE
CREATE DATABASE RealEstateDB;
USE RealEstateDB;

-- USER TABLE
CREATE TABLE User (
    user_id INT PRIMARY KEY,
    name VARCHAR(50),
    surname VARCHAR(50),
    age INT,
    phone VARCHAR(15),
    email VARCHAR(100),
    verify BOOLEAN
);

-- BACKUP TABLE
CREATE TABLE user_backup (
    user_id INT,
    phone VARCHAR(15)
);

-- ROLE TABLES
CREATE TABLE Seller (
    seller_id INT PRIMARY KEY,
    FOREIGN KEY (seller_id) REFERENCES User(user_id)
);

CREATE TABLE Buyer (
    buyer_id INT PRIMARY KEY,
    FOREIGN KEY (buyer_id) REFERENCES User(user_id)
);

CREATE TABLE Broker (
    broker_id INT PRIMARY KEY,
    FOREIGN KEY (broker_id) REFERENCES User(user_id)
);

CREATE TABLE Property (
    property_id INT PRIMARY KEY,
    owner_id INT,
    broker_id INT,
    price DECIMAL(12,2),
    property_type VARCHAR(50) DEFAULT 'Apartment',
    FOREIGN KEY (owner_id) REFERENCES Seller(seller_id),
    FOREIGN KEY (broker_id) REFERENCES Broker(broker_id)
);

-- PRICE HISTORY
CREATE TABLE price_history (
    pid INT,
    old_price DECIMAL(12,2),
    new_price DECIMAL(12,2),
    FOREIGN KEY (pid) REFERENCES Property(property_id)
);

-- ADDRESS TABLE
CREATE TABLE Address (
    address_id INT PRIMARY KEY,
    property_id INT,
    city VARCHAR(50),
    area VARCHAR(50),
    state VARCHAR(50),
    pincode VARCHAR(10),
    country VARCHAR(50),
    FOREIGN KEY (property_id) REFERENCES Property(property_id)
);

-- AREA TABLE
CREATE TABLE Area (
    area_id INT PRIMARY KEY,
    property_id INT,
    length FLOAT,
    width FLOAT,
    net_area FLOAT,
    FOREIGN KEY (property_id) REFERENCES Property(property_id)
);

-- TRANSACTION TABLE
CREATE TABLE TransactionTable (
    transaction_id INT PRIMARY KEY,
    property_id INT,
    buyer_id INT,
    final_price DECIMAL(12,2),
    payment_mode VARCHAR(20),
    transaction_date DATE,
    FOREIGN KEY (property_id) REFERENCES Property(property_id),
    FOREIGN KEY (buyer_id) REFERENCES Buyer(buyer_id)
);

-- INSERT USERS
INSERT INTO User VALUES
(1,'Vats','Shah',21,'9876543210','v1@gmail.com',TRUE),
(2,'Vishal','Patil',30,'9988776655','v2@gmail.com',TRUE),
(3,'Samarth','Chandarana',25,'8899776655','v3@gmail.com',TRUE),
(4,'Raj','Mehta',40,'7766554433','v4@gmail.com',TRUE),
(5,'Kiran','Jain',35,'7766554433','v5@gmail.com',TRUE),
(6,'Ankit','Gupta',28,'8888888888','a2@gmail.com',TRUE),
(7,'Priya','Desai',27,'7777777777','p1@gmail.com',TRUE),
(8,'Rohit','Kulkarni',32,'6666666666','r2@gmail.com',TRUE),
(9,'Sneha','Joshi',29,'5555555555','s1@gmail.com',TRUE),
(10,'Arjun','Singh',33,'4444444444','a3@gmail.com',NULL);

-- INSERT ROLES
INSERT INTO Seller VALUES (1),(2),(3),(4),(5);
INSERT INTO Buyer VALUES (6),(7),(8),(9),(10);
INSERT INTO Broker VALUES (1),(2),(3),(4),(5);

-- PROPERTY DATA
INSERT INTO Property VALUES
(101,1,2,5000000),
(102,2,3,15000000),
(103,3,4,7000000),
(104,4,5,9000000),
(105,5,1,12000000),
(106,1,3,8000000),
(107,2,4,6000000),
(108,3,5,11000000),
(109,4,2,9500000),
(110,5,3,13000000);

-- ADDRESS DATA
INSERT INTO Address VALUES
(1,101,'Pune','Wakad','MH','411057','India'),
(2,102,'Mumbai','Andheri','MH','400053','India'),
(3,103,'Nagpur','Dharampeth','MH','440010','India'),
(4,104,'Delhi','CP','Delhi','110001','India'),
(5,105,'Bangalore','Whitefield','KA','560066','India'),
(6,106,'Pune','Hinjewadi','MH','411057','India'),
(7,107,'Mumbai','Bandra','MH','400050','India'),
(8,108,'Hyderabad','Gachibowli','TS','500032','India'),
(9,109,'Chennai','T Nagar','TN','600017','India'),
(10,110,'Kolkata','Salt Lake','WB','700091','India');

-- AREA DATA
INSERT INTO Area VALUES
(1,101,30,40,1200),(2,102,50,60,3000),(3,103,35,45,1575),
(4,104,40,50,2000),(5,105,60,80,4800),(6,106,25,35,875),
(7,107,20,30,600),(8,108,45,55,2475),(9,109,38,42,1596),(10,110,55,65,3575);

-- TRANSACTION DATA
INSERT INTO TransactionTable VALUES
(1,101,6,5250000,'Cash','2025-01-01'),
(2,102,7,15000000,'Cash','2025-02-01'),
(3,103,8,7200000,'Card','2025-03-01'),
(4,104,9,9200000,'Cash','2025-04-01'),
(5,105,10,12500000,'Cash','2025-05-01'),
(6,106,6,8200000,'Cash','2025-06-01'),
(7,107,7,6100000,'Card','2025-07-01'),
(8,108,8,11500000,'Card','2025-08-01'),
(9,109,9,9700000,'Cash','2025-09-01'),
(10,110,10,13500000,'Card','2025-10-01');

-- FUNCTION
DELIMITER //
CREATE FUNCTION get_total_properties(owner INT)
RETURNS INT
DETERMINISTIC
BEGIN
    DECLARE total INT;
    SELECT COUNT(*) INTO total FROM Property WHERE owner_id = owner;
    RETURN total;
END //
DELIMITER ;

-- PROCEDURES
DELIMITER &&

CREATE PROCEDURE verify_users()
BEGIN
    SELECT * FROM User WHERE verify IS NULL;
END &&

CREATE PROCEDURE get_properties_above_price(IN min_price DECIMAL(12,2))
BEGIN
    SELECT * FROM Property WHERE price > min_price;
END &&

CREATE PROCEDURE sort()
BEGIN
    SELECT * FROM Property WHERE price > 900000;
END &&

DELIMITER ;

-- TRIGGERS
DELIMITER $$

CREATE TRIGGER price_update
AFTER UPDATE ON Property
FOR EACH ROW
BEGIN
    IF OLD.price <> NEW.price THEN
        INSERT INTO price_history(pid, old_price, new_price)
        VALUES (OLD.property_id, OLD.price, NEW.price);
    END IF;
END $$

CREATE TRIGGER back
AFTER INSERT ON User
FOR EACH ROW
BEGIN 
    INSERT INTO user_backup (user_id, phone)
    VALUES (NEW.user_id, NEW.phone);
END $$

DELIMITER ;

-- TEST QUERIES
UPDATE Property SET price = 5500000 WHERE property_id = 101;

SELECT * FROM price_history;
SELECT * FROM user_backup;
SELECT get_total_properties(1);

CALL verify_users();
CALL get_properties_above_price(8000000);

SELECT P.property_id,U.name,P.price
FROM Property P
JOIN User U ON P.owner_id=U.user_id;


SELECT * FROM User;
SELECT * FROM Seller;
SELECT * FROM Buyer;
SELECT * FROM Broker;
SELECT * FROM Property;
SELECT * FROM Address;
SELECT * FROM Area;
SELECT * FROM TransactionTable;
SELECT * FROM price_history;
SELECT * FROM user_backup;

UPDATE Property 
SET price = price + 100000 
WHERE property_id = 101;

show triggers;

SELECT P.property_id, U.name AS Owner, P.price
FROM Property P
JOIN User U ON P.owner_id = U.user_id;

 SELECT P.property_id, P.price,
 A.city, A.area
 FROM Property P
 JOIN Address A ON P.property_id = A.property_id;
 
SELECT * FROM Property 
WHERE price = (SELECT MAX(price) FROM Property);

SELECT owner_id, COUNT(*) AS total_properties
FROM Property
GROUP BY owner_id;

SELECT T.transaction_id,
U.name AS Buyer,
T.final_price,
T.payment_mode
FROM TransactionTable T
JOIN User U ON T.buyer_id = U.user_id;


SELECT get_total_properties(1) AS TotalProperties;


SELECT get_total_properties(1) AS TotalProperties;



CALL verify_users();



CALL sort();



UPDATE Property 
SET price = price + 100000 
WHERE property_id = 101;

select * from price_history;



INSERT INTO User VALUES
(12,'Test','User',22,'9898989898','test@gmail.com',TRUE);

select * from user_backup;


