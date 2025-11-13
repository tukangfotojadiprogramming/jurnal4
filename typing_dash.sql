CREATE DATABASE typing_dash;
USE typing_dash;

CREATE TABLE users (
    user_id INT(11) NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id)
);

CREATE TABLE scores (
    score_id INT(11) NOT NULL AUTO_INCREMENT,
    user_id INT(11) NOT NULL,
    wpm DOUBLE NOT NULL,
    accuracy DOUBLE NOT NULL,
    timestamp DATETIME NOT NULL,
    PRIMARY KEY (score_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE soal (
    soal_id INT(11) NOT NULL AUTO_INCREMENT,
    data TEXT NOT NULL,
    PRIMARY KEY (soal_id)
);

INSERT INTO soal (data) VALUES
('Kamu enggak selalu harus jadi pusat perhatian dan enggak selalu harus cari perhatian. Terkadang berjalan dalam senyap, mengamati tanpa dilihat, berbicara tidak dengan yang kenal, justru mendatangkan hal-hal yang lebih dalam dan apa adanya. Justru membuatmu berada dalam interajsi yang lebih jujur'),
('Jika kamu makin menjadi racun maka aku akan bakar jembatan yang menyatujan kita. Jika aku yag jadi raun itu bagimu, silakan bakar jembatan yang menghubungkan aku denganmu. Dunia ini terlalu luas dan ada miliaran orang. Aku atau kamu, berhak menemukan orang-orang yang lebih baik'),
('Kalah dan gagal dan hidup itu manusiawi. Sikap menghadapinya yang menakutkan posisi sebenarnya. Mereka yang berjiwa pemenang berataruh lagi, mereka yang pencundang bertaruh lagi, mereka yang pencundang menebar fitrah dan iri dengki'),
('Anak itu selalu berusaha terlihat kuat setiap hari. Selalu berusaha terlihat semuanya baik-baik saja'),
('Hidup tak serta-merta berhenti hanya karena hilangnya satu orang. Kelak, pasti akan datang seseorang yang baru, yang memang diperuntukkan menetap satu atap denganmu. Karena, ketulusan kemarin pasti akan dibalas ketulusan juga suatu saat meski bukan dari orang yang sama');