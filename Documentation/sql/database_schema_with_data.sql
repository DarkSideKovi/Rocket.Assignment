/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

CREATE DATABASE IF NOT EXISTS `rocketassignment` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */;
USE `rocketassignment`;

CREATE TABLE IF NOT EXISTS `chat_messages` (
  `id` varchar(36) NOT NULL,
  `sender_id` varchar(36) NOT NULL,
  `receiver_id` varchar(36) NOT NULL,
  `timestamp` datetime NOT NULL,
  `message_type` enum('TEXT','EVENT_REFERENCE') NOT NULL,
  `text_content` text DEFAULT NULL,
  `appointment_id` varchar(36) DEFAULT NULL,
  `is_read` tinyint(1) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `appointment_id` (`appointment_id`),
  KEY `idx_chat_sender_receiver` (`sender_id`,`receiver_id`),
  KEY `idx_chat_receiver_sender` (`receiver_id`,`sender_id`),
  KEY `idx_chat_unread` (`receiver_id`,`is_read`),
  KEY `idx_chat_timestamp` (`timestamp`),
  CONSTRAINT `chat_messages_ibfk_1` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`),
  CONSTRAINT `chat_messages_ibfk_2` FOREIGN KEY (`receiver_id`) REFERENCES `users` (`id`),
  CONSTRAINT `chat_messages_ibfk_3` FOREIGN KEY (`appointment_id`) REFERENCES `consultations` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `chat_messages`;
INSERT INTO `chat_messages` (`id`, `sender_id`, `receiver_id`, `timestamp`, `message_type`, `text_content`, `appointment_id`, `is_read`) VALUES
	('03a54475-be1c-4ab6-81d0-af7334d1f979', 's3', 'c2', '2026-05-18 22:53:19', 'TEXT', 'Helloooo', NULL, 1),
	('25', 'c2', 's3', '2026-05-17 21:15:21', 'TEXT', 'Köszönöm!', NULL, 1),
	('39074aa3-f232-484e-bcce-a6b8bc94269a', 'c2', 's3', '2026-11-20 15:32:42', 'TEXT', 'Készen áll a harmadik feladat?', NULL, 1),
	('437a1696-0473-4db0-a3d2-46a7580deff4', 'c2', 's3', '2026-05-21 13:31:26', 'TEXT', 'Szia', NULL, 1),
	('45f7db3a-5b6c-4da7-ac03-588ff2e5b535', 'c2', 's3', '2026-12-04 11:40:16', 'TEXT', 'Szia!', NULL, 1),
	('6bef1564-ce03-4773-8c75-1fc247cdad15', 's3', 'c2', '2026-12-17 15:13:07', 'TEXT', 'Köszönöm szépen, kiváló ötlet a konzultációs időpontok kiírása, fel is vettem a tervek közé.', NULL, 1),
	('6fcadeb7-d307-4cdb-ae7a-46c7076171bb', 's3', 'c2', '2026-11-20 15:32:54', 'TEXT', 'Igen!', NULL, 1),
	('77f5cc9e-154b-4cdd-861b-7e43ee5c3d7f', 's3', 'c2', '2026-05-17 21:56:58', 'TEXT', 'Hello', NULL, 1),
	('884cdccc-d4c3-4f09-812f-18018be3b15b', 's3', 'c2', '2026-05-19 20:10:14', 'TEXT', 'MIZUUU', NULL, 1),
	('97cf5f26-b915-4e60-a0b8-1b89e2eb05f0', 'c2', 's3', '2026-12-17 15:12:21', 'TEXT', 'A tervek jól néznek ki, talán annyi kiegészítést tennék, hogy a konzulensek tudjanak kiírni időpontokat a naptárba, hogy mikor érnek rá! Ezeket a hallgató le tudja foglalni. Így is csökken az adminisztrációs teher, a két fél gyorsan meg tud egyezni, hogy mikor érnek rá!', NULL, 1),
	('9c4fbed3-dde7-4e0d-b25b-90036df0e16e', 'c2', 's3', '2026-11-20 16:20:11', 'TEXT', 'Igen, máris küldöm!', NULL, 1),
	('b2064114-045f-4d3b-94e7-ab5d732fef9c', 's3', 'c2', '2026-05-17 21:57:04', 'TEXT', 'Mizu?', NULL, 1),
	('c056d7eb-c72e-466f-870d-7bd2358f25e6', 's3', 'c2', '2026-11-20 16:20:39', 'TEXT', 'Okés', NULL, 1),
	('c1cae27e-d0b6-428e-a2d5-00cf419552e1', 'c2', 's3', '2026-12-17 15:10:32', 'TEXT', 'Szia! Köszönöm szépen, máris megnézem!', NULL, 1),
	('cd352e59-74ec-4488-8f48-c547ad03f459', 's3', 'c2', '2026-12-17 15:10:13', 'TEXT', 'Szia! Feltöltöttem a 4. feladathoz a kért dokumentumot.', NULL, 1),
	('d7f0755e-0b69-4171-b1cd-25dd57a3031f', 's3', 'c2', '2026-12-04 11:40:20', 'TEXT', 'Szia!', NULL, 1),
	('d9ac1a2c-3e85-47b8-97a9-41c1c586dd1e', 's4', 'c2', '2026-12-17 19:11:02', 'TEXT', 'Szia!', NULL, 1),
	('e3d715e8-a9c6-46be-a6bf-7609264f8965', 'c2', 's3', '2026-12-17 15:12:45', 'TEXT', 'Megadtam a feladatra kapható maximális pontot.', NULL, 1),
	('e8e13377-224e-45ad-a51a-5c803107feda', 's3', 'c1', '2026-05-21 18:06:17', 'TEXT', 'Hello', NULL, 1),
	('fb10aeaa-050a-46a1-ada1-2dfceef1807d', 's3', 'c2', '2026-11-20 16:20:03', 'TEXT', 'Kérlek add be a feladatot', NULL, 1),
	('msg_1', 's3', 'c2', '2026-05-14 10:00:00', 'TEXT', 'Tisztelt Tanár Úr! Érdeklődnék, hogy van-e még szabad kapacitása szakdolgozókat fogadni a félévben?', NULL, 1),
	('msg_10', 's3', 'c2', '2026-05-15 11:10:00', 'TEXT', 'Nagyon szépen köszönöm! Mikor tudnánk személyesen is egyeztetni a részletekről?', NULL, 1),
	('msg_11', 'c2', 's3', '2026-05-15 13:20:00', 'TEXT', 'A jövő héten kedden, május 19-én bent leszek a tanszéken.', NULL, 1),
	('msg_12', 'c2', 's3', '2026-05-15 13:21:00', 'TEXT', 'Kérem, foglaljon egy időpontot a naptáramban az elérhető sávok egyikére.', NULL, 1),
	('msg_13', 's3', 'c2', '2026-05-15 13:30:00', 'TEXT', 'Rendben, megnézem a szabad időpontokat, és jelzem, amint lefoglaltam.', NULL, 1),
	('msg_14', 's3', 'c2', '2026-05-15 13:34:00', 'EVENT_REFERENCE', NULL, 'cons_3', 1),
	('msg_15', 's3', 'c2', '2026-05-15 13:35:00', 'TEXT', 'Sikerült is! Lefoglaltam a kedd reggel 9 órás időpontot. Megfelelő lesz?', NULL, 1),
	('msg_16', 'c2', 's3', '2026-05-15 14:00:00', 'TEXT', 'Tökéletes. Várom kedden az I épület 214-es teremben. Kérem, hozza magával a kibővített specifikációt is!', NULL, 1),
	('msg_2', 'c2', 's3', '2026-05-14 12:30:00', 'TEXT', 'Kedves Hallgató! Igen, van még 1-2 helyem. Milyen témában gondolkodik?', NULL, 1),
	('msg_3', 's3', 'c2', '2026-05-14 12:45:00', 'TEXT', 'Leginkább a mobilfejlesztés érdekel, azon ventral is a Kotlin Multiplatform technológia.', NULL, 1),
	('msg_4', 'c2', 's3', '2026-05-14 14:00:00', 'TEXT', 'Remek téma, a tanszéken pont indítunk egy ehhez kapcsolódó kutatást.', NULL, 1),
	('msg_5', 'c2', 's3', '2026-05-14 14:02:00', 'TEXT', 'Tudna küldeni egy rövid vázlatot arról, hogy pontosan mit valósítana meg az alkalmazásban?', NULL, 1),
	('msg_6', 's3', 'c2', '2026-05-14 14:15:00', 'TEXT', 'Persze, estére összeírom és átküldöm. Egy egyetemi konzultáció-foglaló rendszert tervezek.', NULL, 1),
	('msg_7', 's3', 'c2', '2026-05-15 09:00:00', 'TEXT', 'Elkészültem a vázlattal. Főleg Compose-t és Koint használnék az architekturához, hogy teljesen KMP kompatibilis legyen.', NULL, 1),
	('msg_8', 'c2', 's3', '2026-05-15 11:00:00', 'TEXT', 'Köszönöm, átnéztem. A tervezet nagyon jónak tűnik, a technológiai stack is modern.', NULL, 1),
	('msg_9', 'c2', 's3', '2026-05-15 11:01:00', 'TEXT', 'Szívesen elvállalom a témavezetését.', NULL, 1),
	('msg_ext_1', 'c1', 's3', '2026-05-16 09:15:00', 'TEXT', 'A szakdolgozat bírálatát feltöltöttem a rendszerbe.', NULL, 1),
	('msg_ext_2', '77', 'c2', '2026-05-17 14:22:00', 'TEXT', 'Szia Tanár Úr, küldtem egy új üzenetet!', NULL, 1);

CREATE TABLE IF NOT EXISTS `comments` (
  `id` varchar(36) NOT NULL,
  `author_id` varchar(36) NOT NULL,
  `target_id` varchar(36) NOT NULL,
  `target_type` enum('DOCUMENT','TASK') NOT NULL,
  `content` text NOT NULL,
  `timestamp` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `author_id` (`author_id`),
  CONSTRAINT `comments_ibfk_1` FOREIGN KEY (`author_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `comments`;
INSERT INTO `comments` (`id`, `author_id`, `target_id`, `target_type`, `content`, `timestamp`) VALUES
	('06166721-e848-47c1-a60e-c1a272c220d1', 'c2', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'TASK', 'A beküldött kódnak vannak hiányosságai, például mi történik ha üres Task-al tér vissza a Repository?', '2026-05-30 23:14:48'),
	('10abe587-a176-4787-9c9e-97941a618801', 's3', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'TASK', 'Valóban, ezt az esetet nem kezeltem! Máris javítom és feltöltöm az új változatot!', '2026-05-30 23:15:24'),
	('22079f03-3667-4c68-8388-ec95f52c89e2', 's3', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'TASK', 'Valóban, ezt az esetet nem kezeltem! Máris javítom és feltöltöm az új változatot!', '2026-05-30 23:15:25'),
	('25372667-5e38-41e3-9524-b66b79d39d3d', 'c2', '165b8378-de56-4fbc-8514-c7513f27fed7', 'TASK', 'Szia, kérlek töltsd fel a haladásod!', '2026-05-21 02:17:29'),
	('2d381594-67d0-4353-bb67-6ddc911ccb36', 's3', '165b8378-de56-4fbc-8514-c7513f27fed7', 'TASK', 'Hello', '2026-05-21 18:03:49'),
	('3ffd599c-1e15-4ca3-bc04-8149d77dbbf2', 's3', 'task_1', 'TASK', 'Sikerült', '2026-05-19 20:41:47'),
	('97daf8a8-fa65-4cfc-80b7-70514993771a', 's3', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'TASK', 'Valóban, ezt az esetet nem kezeltem! Máris javítom és feltöltöm az új változatot!', '2026-05-30 23:15:26'),
	('comment_1', 'c2', 'task_2', 'TASK', 'Kérlek, figyelj oda a teljesítménynövelő indexekre az Exposed tábláknál!', '2026-05-19 08:30:00'),
	('comment_2', 's3', 'task_2', 'TASK', 'Rendben Tanár Úr, a chat_messages táblára már fel is vettem a megfelelő indexeket.', '2026-05-19 09:15:00'),
	('comment_3', 'c2', 'doc_1', 'DOCUMENT', 'Átnéztem az architektúra tervet. A Ktor routing rész nagyon logikusan van felépítve, szép munka!', '2026-05-19 11:00:00'),
	('comment_4', 'c1', 'doc_2', 'DOCUMENT', 'A kutatási rész alapos, de a konklúziót még picit bővíteni kellene a véglegesítés előtt.', '2026-05-19 15:20:00'),
	('comment_5', 's3', 'task_1', 'TASK', 'Ezt a feladatot sikeresen befejeztem és a dokumentációt is csatoltam.', '2026-05-18 10:05:00'),
	('d36c8042-0649-43aa-9895-b3777a396063', 's3', '165b8378-de56-4fbc-8514-c7513f27fed7', 'TASK', 'Hali, itt mit kell csinálni?', '2026-05-21 00:56:49'),
	('fd73ac5d-2874-4299-986b-7a5682079218', 's3', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'TASK', 'Valóban, ezt az esetet nem kezeltem! Máris javítom és feltöltöm az új változatot!', '2026-05-30 23:15:21');

CREATE TABLE IF NOT EXISTS `consultations` (
  `id` varchar(36) NOT NULL,
  `title` varchar(255) NOT NULL,
  `consultant_id` varchar(36) NOT NULL,
  `student_id` varchar(36) DEFAULT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `location` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `consultant_id` (`consultant_id`),
  KEY `student_id` (`student_id`),
  CONSTRAINT `consultations_ibfk_1` FOREIGN KEY (`consultant_id`) REFERENCES `users` (`id`),
  CONSTRAINT `consultations_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `consultations`;
INSERT INTO `consultations` (`id`, `title`, `consultant_id`, `student_id`, `start_time`, `end_time`, `location`) VALUES
	('31a566e8-56c6-4efa-a8ab-0a31617d57cf', 'Konzi', 'c2', 's2', '2026-10-09 10:00:00', '2026-10-09 11:00:00', 'Q'),
	('3b441663-774b-419a-a7fb-5e528cbbd34f', 'Önlab bemutató megbeszélés', 'c2', NULL, '2026-06-03 11:30:00', '2026-06-03 12:30:00', 'Teams'),
	('554ad202-42e6-41ae-927e-181dc341b373', 'Konzi', 'c2', NULL, '2026-10-12 10:00:00', '2026-10-12 11:30:00', 'Q'),
	('55dfcec6-7612-4245-a38c-534d55a5afa7', 'Konzultáció', 'c2', 's3', '2026-09-19 11:00:00', '2026-09-19 11:30:00', 'QBF12'),
	('9eea30de-d733-492e-82be-3085128f690e', 'Konzultacio', 'c2', NULL, '2026-06-01 10:00:00', '2026-06-01 11:30:00', 'Teams'),
	('ad42c084-099d-4917-a3ec-7cc48263e59b', 'Konzi', 'c2', NULL, '2026-12-20 10:00:00', '2026-12-20 11:30:00', 'Q épület'),
	('b3659b49-9ec7-4266-9cdd-bea448278a2d', 'Konzi', 'c2', 's2', '2026-10-08 10:00:00', '2026-10-08 11:00:00', 'QW'),
	('ca4182c0-c098-4b45-a446-1f5c77318abe', 'CÍm', 'c2', 's4', '2026-05-24 10:00:00', '2026-05-24 11:30:00', 'Teams'),
	('cons_1', 'Bevezető megbeszélés', 'c1', 's1', '2026-06-01 10:00:00', '2026-06-01 11:30:00', 'QB202'),
	('cons_2', 'Architektúra áttekintés', 'c2', 's3', '2026-06-01 10:00:00', '2026-06-01 11:30:00', 'I.214'),
	('cons_3', 'Szakdolgozat Egyeztetés (Kedd)', 'c2', 's3', '2026-06-01 10:00:00', '2026-06-01 11:30:00', 'I épület 214-es terem'),
	('cons_4', 'Labor konzultáció', 'c2', 's3', '2026-05-24 10:00:00', '2026-05-24 11:30:00', 'I.214'),
	('eb49be3f-e396-40c2-b149-ba73d29e5a29', 'Konzi', 'c2', 's3', '2026-10-10 09:00:00', '2026-10-10 11:00:00', 'QBF12');

CREATE TABLE IF NOT EXISTS `documents` (
  `id` varchar(36) NOT NULL,
  `uploader_id` varchar(36) NOT NULL,
  `task_id` varchar(36) DEFAULT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_url` varchar(512) NOT NULL,
  `upload_date` datetime NOT NULL,
  `score` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `uploader_id` (`uploader_id`),
  KEY `task_id` (`task_id`),
  CONSTRAINT `documents_ibfk_1` FOREIGN KEY (`uploader_id`) REFERENCES `users` (`id`),
  CONSTRAINT `documents_ibfk_2` FOREIGN KEY (`task_id`) REFERENCES `tasks` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `documents`;
INSERT INTO `documents` (`id`, `uploader_id`, `task_id`, `file_name`, `file_url`, `upload_date`, `score`) VALUES
	('87b33419-422e-4c13-b651-d76081de84bf', 's3', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'ed68d533-d28e-46bb-a929-1492754a54a6_bme_tvsz_2016_elfogadott_mod_20250717_t_s_20250717143237.pdf', './uploads/tasks/ed68d533-d28e-46bb-a929-1492754a54a6_bme_tvsz_2016_elfogadott_mod_20250717_t_s_20250717143237.pdf', '2026-10-07 15:50:09', NULL),
	('doc_1', 's3', 'task_1', 'architektura_terv_v1.pdf', 'https://storage.rocket.com/doc_1.pdf', '2026-05-18 10:00:00', NULL),
	('doc_2', 's1', 'task_3', 'nlp_kutatas.docx', 'https://storage.rocket.com/doc_2.docx', '2026-05-18 14:30:00', 85),
	('f5747e78-3443-4454-b45b-b1133f5a1adf', 's3', '9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'a472f0e3-a9f9-4fd7-ba94-e49293a58988_TasksViewModel.kt', './uploads/tasks/a472f0e3-a9f9-4fd7-ba94-e49293a58988_TasksViewModel.kt', '2026-05-30 23:18:14', NULL);

CREATE TABLE IF NOT EXISTS `pending_topic_applications` (
  `topic_id` varchar(36) NOT NULL,
  `student_id` varchar(36) NOT NULL,
  `status` enum('ACCEPTED','DENIED','PENDING') NOT NULL DEFAULT 'PENDING',
  PRIMARY KEY (`topic_id`,`student_id`),
  KEY `fk_pending_topics_student_id` (`student_id`),
  CONSTRAINT `fk_pending_topics_student_id` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_pending_topics_topic_id` FOREIGN KEY (`topic_id`) REFERENCES `topics` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `pending_topic_applications`;
INSERT INTO `pending_topic_applications` (`topic_id`, `student_id`, `status`) VALUES
	('1811d0dc-02ab-4f5a-91cf-19e1ff7876b2', 's5', 'DENIED'),
	('1811d0dc-02ab-4f5a-91cf-19e1ff7876b2', 's6', 'DENIED'),
	('5a27878c-ec4d-4e11-8c8f-f7a663962c17', 's2', 'DENIED'),
	('5a27878c-ec4d-4e11-8c8f-f7a663962c17', 's4', 'ACCEPTED'),
	('90c7f64a-b655-43c9-899e-c12cbf9e2c26', 's6', 'ACCEPTED'),
	('topic_1', 's3', 'ACCEPTED'),
	('topic_3', 's2', 'ACCEPTED'),
	('topic_3', 's4', 'DENIED');

CREATE TABLE IF NOT EXISTS `tasks` (
  `id` varchar(36) NOT NULL,
  `topic_id` varchar(36) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `deadline` datetime NOT NULL,
  `status` enum('OPEN','IN_PROGRESS','CLOSED') DEFAULT 'OPEN',
  `score` int(11) DEFAULT NULL,
  `max_score` int(11) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `topic_id` (`topic_id`),
  CONSTRAINT `tasks_ibfk_1` FOREIGN KEY (`topic_id`) REFERENCES `topics` (`id`) ON DELETE CASCADE,
  CONSTRAINT `tasks_given_score_check` CHECK (`score` <= `max_score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `tasks`;
INSERT INTO `tasks` (`id`, `topic_id`, `title`, `description`, `deadline`, `status`, `score`, `max_score`) VALUES
	('165b8378-de56-4fbc-8514-c7513f27fed7', 'topic_1', 'Új feladat', 'Szuperúj feladat', '2026-05-21 23:59:00', 'CLOSED', 8, 10),
	('75b34826-7b61-47b3-8288-1e7f2963740f', '90c7f64a-b655-43c9-899e-c12cbf9e2c26', 'Hozzál lisztet', 'min. 2kg.', '2026-05-30 23:59:00', 'CLOSED', 1, 1),
	('9fd010c8-a85c-4afb-91cf-b86bd3e18bf3', 'topic_1', 'Feladat', 'Feladat', '2026-05-30 15:59:00', 'OPEN', NULL, 10),
	('b8790b97-d6dc-4897-a2b7-9a4d050b764d', '5a27878c-ec4d-4e11-8c8f-f7a663962c17', 'Nutellás palacsinta x2', 'Nutellás palacsinta sütés', '2026-05-22 15:59:00', 'CLOSED', 2, 2),
	('f301ca22-6b1d-49f8-b6d6-6cfc90558050', 'topic_3', 'Feladat', 'Feladat', '2026-05-30 23:59:00', 'CLOSED', 5, 10),
	('task_1', 'topic_1', 'Architektúra terv', 'Ktor/Compose protokoll.', '2026-05-25 23:59:00', 'CLOSED', 10, 10),
	('task_2', 'topic_1', 'Adatbázis sémák', 'Exposed táblák.', '2026-05-28 23:59:00', 'CLOSED', 3, 5),
	('task_3', 'topic_2', 'Prototípus', 'NLP alapú pontozás.', '2026-06-01 12:00:00', 'OPEN', NULL, 1);

CREATE TABLE IF NOT EXISTS `topics` (
  `id` varchar(36) NOT NULL,
  `consultant_id` varchar(36) NOT NULL,
  `student_id` varchar(36) DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `status` enum('AVAILABLE','TAKEN','CLOSED') DEFAULT 'AVAILABLE',
  `category` varchar(255) DEFAULT NULL,
  `subject` enum('Önálló Laboratórium','Szakdolgozat') NOT NULL,
  `final_grade` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `consultant_id` (`consultant_id`),
  KEY `student_id` (`student_id`),
  CONSTRAINT `topics_ibfk_1` FOREIGN KEY (`consultant_id`) REFERENCES `users` (`id`),
  CONSTRAINT `topics_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `topics`;
INSERT INTO `topics` (`id`, `consultant_id`, `student_id`, `title`, `description`, `status`, `category`, `subject`, `final_grade`) VALUES
	('1811d0dc-02ab-4f5a-91cf-19e1ff7876b2', 'c2', NULL, 'Mikroszolgáltatás-alapú webáruház tervezése', 'Egy elekronikai cikkekkel kereskedő webáruház elkészítése a cél.', 'AVAILABLE', 'Technológia', 'Önálló Laboratórium', NULL),
	('5a27878c-ec4d-4e11-8c8f-f7a663962c17', 'c2', 's4', 'Okosotthon-szenzorhálózat és energiafogyasztás-elemző platform fejlesztése', 'A téma célja egy IoT-rendszer megtervezése és megvalósítása, amely ESP32 mikrokontrollerekkel gyűjti a helyiségek hőmérséklet-, páratartalom- és áramfogyasztási adatait MQTT-protokollon keresztül.', 'TAKEN', 'Technológia', 'Önálló Laboratórium', NULL),
	('90c7f64a-b655-43c9-899e-c12cbf9e2c26', 'c2', 's6', 'Valós idejű tömegközlekedési útvonaltervező és forgalom-előrejelző alkalmazás', 'A feladat egy nyílt GTFS- és GTFS-Realtime-adatfolyamokat feldolgozó mobilalkalmazás és háttérszolgáltatás elkészítése.', 'TAKEN', NULL, 'Önálló Laboratórium', 5),
	('topic_1', 'c2', 's3', 'Egyetemi konzultáció-foglaló rendszer fejlesztése KMP alapon', 'A feladat egy modern, multiplatform (Android, iOS, Desktop) alkalmazás elkészítése Jetpack Compose és Ktor segítségével.', 'TAKEN', 'Szoftver', 'Szakdolgozat', 4),
	('topic_2', 'c1', NULL, 'Automata bíráló rendszer mikroszolgáltatás architektúrában', 'Dokumentumok automatikus pontozása és elemzése gépi tanulási algoritmusok segítségével.', 'AVAILABLE', 'Szoftver', 'Szakdolgozat', NULL),
	('topic_3', 'c2', 's2', 'Okos naptár integráció viselkedéselemzéssel', 'Szabad időpontok automatikus kiajánlása gépi tanulással', 'TAKEN', 'Szoftver', 'Önálló Laboratórium', NULL);

CREATE TABLE IF NOT EXISTS `users` (
  `id` varchar(36) NOT NULL,
  `name` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `role` enum('STUDENT','CONSULTANT') NOT NULL,
  `department` varchar(512) DEFAULT NULL,
  `applied_topic_id` varchar(36) DEFAULT NULL,
  `consultant_id` varchar(36) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  KEY `consultant_id` (`consultant_id`),
  KEY `fk_applied_topic` (`applied_topic_id`),
  CONSTRAINT `fk_applied_topic` FOREIGN KEY (`applied_topic_id`) REFERENCES `topics` (`id`),
  CONSTRAINT `users_ibfk_1` FOREIGN KEY (`consultant_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

DELETE FROM `users`;
INSERT INTO `users` (`id`, `name`, `email`, `password`, `role`, `department`, `applied_topic_id`, `consultant_id`) VALUES
	('77', 'Teszt Tamás', 'tamas.teszt@stud.bme.hu', '12', 'STUDENT', NULL, NULL, NULL),
	('c1', 'Gazdi Laci', 'gazdi.laci@aut.bme.hu', NULL, 'CONSULTANT', NULL, NULL, NULL),
	('c2', 'Laci', 'laci.konzulens@aut.bme.hu', 'kotlin', 'CONSULTANT', 'Automatizálási és Alkalmazott Informatikai Tanszék', NULL, NULL),
	('s1', 'Kiss Ádám', 'adam.kiss@stud.bme.hu', NULL, 'STUDENT', NULL, 'topic_2', 'c1'),
	('s2', '13', '13', '13', 'STUDENT', NULL, 'topic_3', 'c2'),
	('s3', 'Dávid', 'david.hallgato@stud.bme.hu', '1234', 'STUDENT', NULL, 'topic_1', 'c2'),
	('s4', '14', '14', '14', 'STUDENT', NULL, '5a27878c-ec4d-4e11-8c8f-f7a663962c17', 'c2'),
	('s5', 'Roland', 'roland.hallgato@stud.bme.hu', '4321', 'STUDENT', NULL, NULL, NULL),
	('s6', '16', '16', '16', 'STUDENT', NULL, '90c7f64a-b655-43c9-899e-c12cbf9e2c26', 'c2');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
