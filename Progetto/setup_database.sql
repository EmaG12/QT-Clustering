CREATE DATABASE IF NOT EXISTS MapDB;

CREATE USER 'MapUser'@'localhost' IDENTIFIED WITH mysql_native_password BY 'map';

GRANT CREATE, SELECT, INSERT, DELETE ON MapDB.* TO 'MapUser'@'localhost';

USE MapDB;

CREATE TABLE IF NOT EXISTS playtennis (
    outlook VARCHAR(10),
    temperature FLOAT(5,2),
    umidity VARCHAR(10),
    wind VARCHAR(10),
    play VARCHAR(10)
);

INSERT INTO playtennis VALUES ('sunny',30.3,'high','weak','no');
INSERT INTO playtennis VALUES ('sunny',30.3,'high','strong','no');
INSERT INTO playtennis VALUES ('overcast',30.0,'high','weak','yes');
INSERT INTO playtennis VALUES ('rain',13.0,'high','weak','yes');
INSERT INTO playtennis VALUES ('rain',0.0,'normal','weak','yes');
INSERT INTO playtennis VALUES ('rain',0.0,'normal','strong','no');
INSERT INTO playtennis VALUES ('overcast',0.1,'normal','strong','yes');
INSERT INTO playtennis VALUES ('sunny',13.0,'high','weak','no');
INSERT INTO playtennis VALUES ('sunny',0.1,'normal','weak','yes');
INSERT INTO playtennis VALUES ('rain',12.0,'normal','weak','yes');
INSERT INTO playtennis VALUES ('sunny',12.5,'normal','strong','yes');
INSERT INTO playtennis VALUES ('overcast',12.5,'high','strong','yes');
INSERT INTO playtennis VALUES ('overcast',29.21,'normal','weak','yes');
INSERT INTO playtennis VALUES ('rain',12.5,'high','strong','no');

