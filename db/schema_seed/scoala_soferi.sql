-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 17, 2026 at 11:42 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `scoala_soferi`
--

-- --------------------------------------------------------

--
-- Table structure for table `categorie`
--

CREATE TABLE `categorie` (
  `cod` varchar(5) NOT NULL,
  `descriere` varchar(255) DEFAULT NULL,
  `varsta_minima` int(11) NOT NULL,
  `pret` decimal(10,2) NOT NULL DEFAULT 0.00
) ;

--
-- Dumping data for table `categorie`
--

INSERT INTO `categorie` (`cod`, `descriere`, `varsta_minima`, `pret`) VALUES
('A1', 'Motociclete pana la 125 cmc', 16, 1800.00),
('A2', 'Motociclete pana la 35 kW', 18, 2200.00),
('B', 'Autoturisme', 18, 2500.00),
('C', 'Camioane', 21, 3800.00),
('D', 'Autobuze', 24, 4200.00);

-- --------------------------------------------------------

--
-- Table structure for table `cont`
--

CREATE TABLE `cont` (
  `id_cont` int(11) NOT NULL,
  `nume_utilizator` varchar(50) NOT NULL,
  `parola` varchar(255) NOT NULL,
  `rol` varchar(20) NOT NULL
) ;

--
-- Dumping data for table `cont`
--

INSERT INTO `cont` (`id_cont`, `nume_utilizator`, `parola`, `rol`) VALUES
(5, 'admin', '$2a$10$pCY48dCjMDXCUouzFUBMh.WjZfNrOvkr.NHM/xvnlkiHRjB6WIkS.', 'administrator'),
(6, 'Cosmos', '$2a$10$rlDQVDPfXk/x9oI2NFOoAeEvTsToWFE26gZjFTA4baXlOB6LoIP6O', 'instructor'),
(7, 'Lazar', '$2a$10$UJoKkhrKSwonuKMuPQe2beBRGzq52G/J.L3FKwCESKTIdPQ9SjcW2', 'cursant'),
(8, 'inst.popescu', '$2a$10$RC0GAel/Ftu/9p/K65X/C.m8bpcDlJUzoSlQ7pdpSPX6v1Z/potRe', 'instructor'),
(9, 'inst.ionescu', '$2a$10$MjE8s.2voKz.D59w8tw2weD5njQcULZW.Tohoshyv80UJXwS91JUy', 'instructor'),
(10, 'inst.muresan', '$2a$10$HrkB0aHGNtUFD6ETF1mCKers6mfYYCKMioP.ObW3Q2Vj.JW5y32JG', 'instructor'),
(11, 'inst.moldovan', '$2a$10$PnSRHh6i84Z0d9OoB24bQOGo/3WOHYkR5DnUS3831bc2vDrUk/.he', 'instructor'),
(12, 'inst.toma', '$2a$10$WhXMPevQSliXTlYGEvpNqumDNztFESx2yxK8YP5z5FZH2EyfQnbx.', 'instructor'),
(13, 'curs.rusu', '$2a$10$zLf1bz6/qM9nmwF4aHARYuYtYQWmAsrXO5gx8z6XlO55ZS6n4ZUd.', 'cursant'),
(14, 'curs.stan', '$2a$10$mHStk3XZ3m.Af/cr7tdkOetyGbZgaaevt1d5Hz609Lu7gU/cz7UJq', 'cursant'),
(15, 'curs.dobre', '$2a$10$6SlOaGEcVnLmTe19QZ6rkOzdm8WQyYE7fKkWz2gKyTf4uWVErfc/W', 'cursant'),
(16, 'curs.neagu', '$2a$10$5YBSiRNGnDdedMPnm5uYYuzpD8iELbrbMQK6iZ4X8IYIfBxAEv14.', 'cursant'),
(17, 'curs.pascu', '$2a$10$.zu/BQxP5s0Ogo2Fg1oUQuUfRSdyqagpKG5uPDYz65rdNu6wqfMSy', 'cursant'),
(18, 'curs.voicu', '$2a$10$tnkztrctrbcAbCSlCVm0Pu.HjjxLEGIB9LvWRoTcvjfVtRz3e2oni', 'cursant'),
(19, 'curs.enache', '$2a$10$xMhF4.oa71tkef2lu0Gkr.lQDTGGMQoJgN9H5BNnoHSycYM9H59si', 'cursant'),
(20, 'curs.cristea', '$2a$10$OppV1AapF0PB4IpGYT3g2.EHyLiqMgDGiW944aWNFMWCII/dXJ0Sy', 'cursant'),
(21, 'curs.sandu', '$2a$10$mLW0qoU1TylbGRy/RNAe8eCrKj7cs0yaZaQ6P24M/OzUYB8hd.cTG', 'cursant'),
(22, 'curs.matei', '$2a$10$ONo7q8wI3JcmOS7.YJkZbutYzmznECqRKCaWcE0UVP0yvH5EnkcSu', 'cursant'),
(23, 'curs.florea', '$2a$10$6Q6mcd/RqQ7hqr1axZ7EteuI.DYHoxcV46kwYeoHiiFJFZtaZOXy6', 'cursant'),
(24, 'curs.barbu', '$2a$10$Uv7/.z07Om801IC7dPuCqeKWvGjxikB6U8chzK2JGiCc7N0.BV10.', 'cursant');

-- --------------------------------------------------------

--
-- Table structure for table `cursant`
--

CREATE TABLE `cursant` (
  `id_cursant` int(11) NOT NULL,
  `nume` varchar(60) NOT NULL,
  `prenume` varchar(60) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `data_nastere` date NOT NULL,
  `telefon` varchar(20) DEFAULT NULL,
  `id_cont` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `cursant`
--

INSERT INTO `cursant` (`id_cursant`, `nume`, `prenume`, `email`, `data_nastere`, `telefon`, `id_cont`) VALUES
(3, 'Lazar', 'Alin', NULL, '2005-12-13', NULL, 7),
(4, 'Rusu', 'Ana', 'ana.rusu@exemplu.ro', '2007-04-12', '0741100201', 13),
(5, 'Stan', 'Vlad', 'vlad.stan@exemplu.ro', '2009-02-20', '0741100202', 14),
(6, 'Dobre', 'Ioana', 'ioana.dobre@exemplu.ro', '2005-09-03', '0741100203', 15),
(7, 'Neagu', 'Razvan', 'razvan.neagu@exemplu.ro', '2004-06-15', '0741100204', 16),
(8, 'Pascu', 'Teodora', 'teodora.pascu@exemplu.ro', '2006-11-28', '0741100205', 17),
(9, 'Voicu', 'Stefan', 'stefan.voicu@exemplu.ro', '2003-01-19', '0741100206', 18),
(10, 'Enache', 'Maria', 'maria.enache@exemplu.ro', '2004-08-22', '0741100207', 19),
(11, 'Cristea', 'Andrei', 'andrei.cristea@exemplu.ro', '2000-03-08', '0741100208', 20),
(12, 'Sandu', 'Diana', 'diana.sandu@exemplu.ro', '2006-05-14', '0741100209', 21),
(13, 'Matei', 'Gabriel', 'gabriel.matei@exemplu.ro', '2002-12-01', '0741100210', 22),
(14, 'Florea', 'Bianca', 'bianca.florea@exemplu.ro', '2005-07-30', '0741100211', 23),
(15, 'Barbu', 'Florin', 'florin.barbu@exemplu.ro', '1999-10-11', '0741100212', 24);

-- --------------------------------------------------------

--
-- Table structure for table `dosar_inscriere`
--

CREATE TABLE `dosar_inscriere` (
  `id_dosar` int(11) NOT NULL,
  `data_inscriere` date NOT NULL DEFAULT curdate(),
  `status` varchar(15) NOT NULL DEFAULT 'activ',
  `fisa_medicala` tinyint(1) NOT NULL DEFAULT 0,
  `id_cursant` int(11) NOT NULL,
  `id_serie` int(11) NOT NULL,
  `cod_categorie` varchar(5) NOT NULL
) ;

--
-- Dumping data for table `dosar_inscriere`
--

INSERT INTO `dosar_inscriere` (`id_dosar`, `data_inscriere`, `status`, `fisa_medicala`, `id_cursant`, `id_serie`, `cod_categorie`) VALUES
(3, '2026-12-17', 'activ', 1, 3, 1, 'B'),
(4, '2026-11-18', 'activ', 1, 4, 3, 'B'),
(5, '2026-11-10', 'activ', 1, 5, 3, 'A1'),
(6, '2026-11-05', 'activ', 0, 6, 3, 'B'),
(7, '2026-11-03', 'activ', 1, 7, 3, 'B'),
(8, '2026-11-02', 'activ', 1, 8, 3, 'B'),
(9, '2026-11-01', 'activ', 1, 9, 3, 'A2'),
(10, '2026-10-12', 'activ', 1, 10, 2, 'B'),
(11, '2026-10-08', 'activ', 1, 11, 2, 'C'),
(12, '2026-10-05', 'activ', 1, 12, 2, 'B'),
(13, '2026-10-04', 'activ', 1, 13, 2, 'B'),
(14, '2026-10-02', 'activ', 1, 14, 2, 'B'),
(15, '2026-10-01', 'activ', 1, 15, 2, 'B');

-- --------------------------------------------------------

--
-- Table structure for table `examen`
--

CREATE TABLE `examen` (
  `id_examen` int(11) NOT NULL,
  `tip_examen` varchar(10) NOT NULL,
  `data_examen` date NOT NULL,
  `rezultat` varchar(10) DEFAULT NULL,
  `id_dosar` int(11) NOT NULL
) ;

--
-- Dumping data for table `examen`
--

INSERT INTO `examen` (`id_examen`, `tip_examen`, `data_examen`, `rezultat`, `id_dosar`) VALUES
(1, 'teoretic', '2026-12-18', 'admis', 10),
(2, 'practic', '2027-02-12', 'respins', 10);

-- --------------------------------------------------------

--
-- Table structure for table `indisponibilitate`
--

CREATE TABLE `indisponibilitate` (
  `id_indisponibilitate` int(11) NOT NULL,
  `data` date NOT NULL,
  `ora_inceput` time NOT NULL,
  `ora_sfarsit` time NOT NULL,
  `motiv` varchar(255) DEFAULT NULL,
  `id_cursant` int(11) DEFAULT NULL,
  `id_instructor` int(11) DEFAULT NULL
) ;

--
-- Dumping data for table `indisponibilitate`
--

INSERT INTO `indisponibilitate` (`id_indisponibilitate`, `data`, `ora_inceput`, `ora_sfarsit`, `motiv`, `id_cursant`, `id_instructor`) VALUES
(1, '2026-12-19', '08:00:00', '20:00:00', 'nu stiu exact', NULL, 2),
(2, '2026-12-20', '08:00:00', '12:00:00', NULL, 3, NULL),
(3, '2026-12-21', '08:00:00', '13:00:00', 'Programare RAR / verificare medicala', NULL, 3),
(4, '2026-12-22', '14:00:00', '19:00:00', 'Concediu personal', NULL, 4),
(5, '2026-12-22', '08:00:00', '12:00:00', 'Cursuri / examen la facultate', 4, NULL),
(6, '2026-12-23', '12:00:00', '18:00:00', 'Deplasare de serviciu', 10, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `instructor`
--

CREATE TABLE `instructor` (
  `id_instructor` int(11) NOT NULL,
  `nume` varchar(60) NOT NULL,
  `prenume` varchar(60) NOT NULL,
  `atestat` varchar(50) DEFAULT NULL,
  `id_cont` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `instructor`
--

INSERT INTO `instructor` (`id_instructor`, `nume`, `prenume`, `atestat`, `id_cont`) VALUES
(2, 'Cosma', 'Alex', 'at01', 6),
(3, 'Popescu', 'Mihai', 'AT-2020-101', 8),
(4, 'Ionescu', 'Elena', 'AT-2021-204', 9),
(5, 'Muresan', 'Dan', 'AT-2019-087', 10),
(6, 'Moldovan', 'Cristina', 'AT-2022-315', 11),
(7, 'Toma', 'Bogdan', 'AT-2023-412', 12);

-- --------------------------------------------------------

--
-- Table structure for table `plata`
--

CREATE TABLE `plata` (
  `id_plata` int(11) NOT NULL,
  `data_plata` date NOT NULL DEFAULT curdate(),
  `metoda_plata` varchar(30) NOT NULL,
  `suma` decimal(10,2) NOT NULL,
  `id_dosar` int(11) NOT NULL
) ;

--
-- Dumping data for table `plata`
--

INSERT INTO `plata` (`id_plata`, `data_plata`, `metoda_plata`, `suma`, `id_dosar`) VALUES
(1, '2026-12-17', 'card', 2500.00, 3),
(2, '2026-11-18', 'card', 1000.00, 4),
(3, '2026-11-10', 'card', 900.00, 5),
(4, '2026-11-03', 'transfer bancar', 700.00, 7),
(5, '2026-11-21', 'numerar', 800.00, 7),
(6, '2026-11-02', 'transfer bancar', 1200.00, 8),
(7, '2026-11-20', 'card', 1300.00, 8),
(8, '2026-11-01', 'card', 1200.00, 9),
(9, '2026-10-12', 'numerar', 1200.00, 10),
(10, '2026-10-30', 'transfer bancar', 1300.00, 10),
(11, '2026-10-08', 'transfer bancar', 1900.00, 11),
(12, '2026-10-26', 'card', 1900.00, 11),
(13, '2026-10-05', 'numerar', 1000.00, 12),
(14, '2026-10-23', 'transfer bancar', 1000.00, 12),
(15, '2026-10-04', 'card', 1200.00, 13),
(16, '2026-10-22', 'card', 1300.00, 13),
(17, '2026-10-02', 'card', 1200.00, 14),
(18, '2026-10-20', 'transfer bancar', 1300.00, 14),
(19, '2026-10-01', 'numerar', 1200.00, 15),
(20, '2026-10-19', 'numerar', 1300.00, 15),
(21, '2026-12-17', 'card', 100.00, 4);

-- --------------------------------------------------------

--
-- Table structure for table `sala`
--

CREATE TABLE `sala` (
  `id_sala` int(11) NOT NULL,
  `denumire` varchar(100) NOT NULL,
  `capacitate` int(11) NOT NULL
) ;

--
-- Dumping data for table `sala`
--

INSERT INTO `sala` (`id_sala`, `denumire`, `capacitate`) VALUES
(1, 'Sala 1', 20),
(2, 'Sala 2', 15),
(3, 'Sala 3', 25);

-- --------------------------------------------------------

--
-- Table structure for table `sedinta_practica`
--

CREATE TABLE `sedinta_practica` (
  `id_sedinta` int(11) NOT NULL,
  `data_ora` datetime NOT NULL,
  `durata_minute` int(11) NOT NULL,
  `calificativ` varchar(30) DEFAULT NULL,
  `observatii` text DEFAULT NULL,
  `status` varchar(15) NOT NULL DEFAULT 'programata',
  `id_dosar` int(11) NOT NULL,
  `id_instructor` int(11) NOT NULL,
  `id_vehicul` int(11) NOT NULL
) ;

--
-- Dumping data for table `sedinta_practica`
--

INSERT INTO `sedinta_practica` (`id_sedinta`, `data_ora`, `durata_minute`, `calificativ`, `observatii`, `status`, `id_dosar`, `id_instructor`, `id_vehicul`) VALUES
(1, '2026-12-18 15:30:00', 60, 'Bine', 'Trebuie sa mai lucreze la parcarea laterala cu spatele', 'efectuata', 3, 2, 2),
(2, '2026-12-18 10:00:00', 60, NULL, NULL, 'efectuata', 3, 2, 1),
(3, '2026-12-18 11:00:00', 60, 'Foarte bine', 'se romanda sa se uite mai mult in oglinzi', 'efectuata', 3, 2, 1),
(4, '2027-10-10 10:00:00', 120, NULL, NULL, 'anulata', 3, 2, 1),
(5, '2026-10-06 10:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 13, 6, 3),
(6, '2026-10-07 09:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 13, 3, 3),
(7, '2026-10-08 14:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 12, 3, 4),
(8, '2026-10-12 13:00:00', 60, 'Satisfăcător', 'A franat brusc la doua treceri de pietoni, de lucrat anticiparea.', 'efectuata', 14, 4, 4),
(9, '2026-10-13 09:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 15, 7, 5),
(10, '2026-10-14 17:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 10, 4, 4),
(11, '2026-10-15 16:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 12, 3, 5),
(12, '2026-10-15 17:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 11, 5, 7),
(13, '2026-10-16 10:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 10, 3, 4),
(14, '2026-10-19 18:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 14, 4, 4),
(15, '2026-10-20 09:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 10, 3, 3),
(16, '2026-10-20 13:00:00', 60, 'Nesatisfăcător', 'Neacordare de prioritate corectata de instructor; necesare exercitii in intersectii dirijate.', 'efectuata', 15, 7, 5),
(17, '2026-10-21 17:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 15, 7, 3),
(18, '2026-10-22 08:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 13, 3, 5),
(19, '2026-10-22 11:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 15, 3, 3),
(20, '2026-10-23 14:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 11, 7, 7),
(21, '2026-10-23 14:00:00', 60, 'Satisfăcător', 'Ezitari la intrarea in sensul giratoriu; necesita exercitiu suplimentar.', 'efectuata', 14, 4, 4),
(22, '2026-10-23 17:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 13, 6, 3),
(23, '2026-10-24 16:00:00', 60, 'Nesatisfăcător', 'Neacordare de prioritate corectata de instructor; necesare exercitii in intersectii dirijate.', 'efectuata', 10, 3, 3),
(24, '2026-10-26 14:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 12, 3, 4),
(25, '2026-10-27 11:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 12, 6, 5),
(26, '2026-10-27 12:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 15, 3, 5),
(27, '2026-10-28 08:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 12, 6, 4),
(28, '2026-10-28 09:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 11, 7, 7),
(29, '2026-10-28 11:00:00', 60, 'Nesatisfăcător', 'Neacordare de prioritate corectata de instructor; necesare exercitii in intersectii dirijate.', 'efectuata', 10, 3, 4),
(30, '2026-10-29 08:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 14, 4, 3),
(31, '2026-10-29 08:00:00', 60, 'Nesatisfăcător', 'Neacordare de prioritate corectata de instructor; necesare exercitii in intersectii dirijate.', 'efectuata', 15, 7, 5),
(32, '2026-10-30 12:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 12, 3, 5),
(33, '2026-10-31 14:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 14, 4, 4),
(34, '2026-10-31 17:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 15, 3, 5),
(35, '2026-11-02 10:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 13, 6, 3),
(36, '2026-11-02 16:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 15, 7, 5),
(37, '2026-11-03 11:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 9, 5, 6),
(38, '2026-11-04 15:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 12, 6, 5),
(39, '2026-11-04 15:00:00', 60, 'Foarte bine', 'Respecta prioritatea si semnalizeaza corect in sensurile giratorii.', 'efectuata', 14, 4, 3),
(40, '2026-11-04 17:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 10, 4, 4),
(41, '2026-11-05 11:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 13, 3, 3),
(42, '2026-11-05 13:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 12, 3, 5),
(43, '2026-11-05 17:00:00', 60, 'Foarte bine', 'Respecta prioritatea si semnalizeaza corect in sensurile giratorii.', 'efectuata', 14, 4, 3),
(44, '2026-11-05 18:00:00', 60, 'Foarte bine', 'Respecta prioritatea si semnalizeaza corect in sensurile giratorii.', 'efectuata', 15, 7, 5),
(45, '2026-11-06 11:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 15, 3, 3),
(46, '2026-11-06 13:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 8, 6, 3),
(47, '2026-11-07 08:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 11, 7, 7),
(48, '2026-11-07 09:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 9, 5, 6),
(49, '2026-11-09 15:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 8, 6, 5),
(50, '2026-11-09 15:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 11, 5, 7),
(51, '2026-11-10 09:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 6, 6, 3),
(52, '2026-11-10 13:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 10, 3, 3),
(53, '2026-11-10 13:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 13, 6, 5),
(54, '2026-11-10 16:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 14, 4, 4),
(55, '2026-11-11 08:00:00', 60, 'Satisfăcător', 'Ezitari la intrarea in sensul giratoriu; necesita exercitiu suplimentar.', 'efectuata', 15, 3, 5),
(56, '2026-11-11 13:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 7, 7, 4),
(57, '2026-11-12 17:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 11, 7, 7),
(58, '2026-11-12 18:00:00', 60, 'Satisfăcător', 'Ezitari la intrarea in sensul giratoriu; necesita exercitiu suplimentar.', 'efectuata', 7, 7, 4),
(59, '2026-11-13 09:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 8, 4, 3),
(60, '2026-11-13 09:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 12, 6, 5),
(61, '2026-11-13 10:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 15, 7, 3),
(62, '2026-11-13 11:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 11, 7, 7),
(63, '2026-11-14 08:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 5, 5, 6),
(64, '2026-11-14 08:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 6, 6, 3),
(65, '2026-11-14 09:00:00', 60, 'Satisfăcător', 'Ezitari la intrarea in sensul giratoriu; necesita exercitiu suplimentar.', 'efectuata', 13, 6, 3),
(66, '2026-11-14 10:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 7, 3, 5),
(67, '2026-11-14 17:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 10, 4, 3),
(68, '2026-11-16 16:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 5, 5, 6),
(69, '2026-11-18 09:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 12, 6, 4),
(70, '2026-11-18 14:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 14, 4, 3),
(71, '2026-11-18 18:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 13, 3, 5),
(72, '2026-11-20 15:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 14, 4, 4),
(73, '2026-11-21 08:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 13, 6, 5),
(74, '2026-11-21 11:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 14, 4, 4),
(75, '2026-11-23 09:00:00', 60, 'Satisfăcător', 'A franat brusc la doua treceri de pietoni, de lucrat anticiparea.', 'efectuata', 12, 6, 4),
(76, '2026-11-23 13:00:00', 60, NULL, 'Anulata la cererea cursantului', 'anulata', 12, 6, 5),
(77, '2026-11-24 08:00:00', 60, 'Satisfăcător', 'Ezitari la intrarea in sensul giratoriu; necesita exercitiu suplimentar.', 'efectuata', 11, 7, 7),
(78, '2026-11-24 16:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 9, 5, 6),
(79, '2026-11-24 17:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 4, 4, 4),
(80, '2026-11-25 09:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 7, 7, 4),
(81, '2026-11-25 18:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 15, 3, 5),
(82, '2026-11-26 17:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 12, 3, 4),
(83, '2026-11-27 08:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 11, 5, 7),
(84, '2026-11-27 09:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 15, 7, 5),
(85, '2026-11-27 16:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 14, 4, 4),
(86, '2026-11-28 12:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 7, 7, 4),
(87, '2026-11-28 13:00:00', 60, 'Satisfăcător', 'Ezitari la intrarea in sensul giratoriu; necesita exercitiu suplimentar.', 'efectuata', 13, 3, 3),
(88, '2026-11-28 15:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 6, 4, 5),
(89, '2026-11-28 17:00:00', 60, 'Foarte bine', 'Respecta prioritatea si semnalizeaza corect in sensurile giratorii.', 'efectuata', 14, 4, 3),
(90, '2026-11-30 13:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 14, 4, 3),
(91, '2026-12-01 11:00:00', 60, 'Foarte bine', 'Respecta prioritatea si semnalizeaza corect in sensurile giratorii.', 'efectuata', 7, 7, 4),
(92, '2026-12-01 15:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 11, 7, 7),
(93, '2026-12-01 15:00:00', 60, 'Satisfăcător', 'A franat brusc la doua treceri de pietoni, de lucrat anticiparea.', 'efectuata', 13, 6, 3),
(94, '2026-12-02 15:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 15, 7, 3),
(95, '2026-12-02 17:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 14, 4, 4),
(96, '2026-12-03 09:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 5, 5, 6),
(97, '2026-12-03 11:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 15, 7, 5),
(98, '2026-12-04 08:00:00', 60, NULL, 'Anulata la cererea cursantului', 'anulata', 6, 6, 5),
(99, '2026-12-04 09:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 9, 7, 6),
(100, '2026-12-04 10:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 10, 4, 3),
(101, '2026-12-04 12:00:00', 60, 'Nesatisfăcător', 'Neacordare de prioritate corectata de instructor; necesare exercitii in intersectii dirijate.', 'efectuata', 6, 6, 3),
(102, '2026-12-04 13:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 5, 5, 6),
(103, '2026-12-05 08:00:00', 60, 'Nesatisfăcător', 'Motor oprit repetat la plecarea de pe loc; sesiune dedicata controlului ambreiajului.', 'efectuata', 9, 7, 6),
(104, '2026-12-05 15:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 15, 7, 5),
(105, '2026-12-07 09:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 7, 3, 5),
(106, '2026-12-07 09:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 8, 4, 3),
(107, '2026-12-07 11:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 9, 7, 6),
(108, '2026-12-07 14:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 4, 3, 3),
(109, '2026-12-07 14:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 13, 6, 5),
(110, '2026-12-07 15:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 12, 3, 5),
(111, '2026-12-07 18:00:00', 60, 'Bine', 'Manevra de intoarcere din trei miscari reusita, usor ezitant la trafic.', 'efectuata', 14, 4, 4),
(112, '2026-12-07 18:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 15, 7, 3),
(113, '2026-12-08 11:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 10, 4, 3),
(114, '2026-12-09 08:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 15, 7, 5),
(115, '2026-12-09 10:00:00', 60, 'Foarte bine', 'Mentine bine banda de rulare si distanta de siguranta.', 'efectuata', 8, 6, 5),
(116, '2026-12-10 10:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 8, 4, 3),
(117, '2026-12-10 18:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 14, 4, 4),
(118, '2026-12-11 10:00:00', 60, 'Bine', 'Evolutie constanta, mai trebuie lucrata asigurarea in oglinda dreapta.', 'efectuata', 8, 6, 5),
(119, '2026-12-12 08:00:00', 60, 'Foarte bine', 'Control foarte bun al ambreiajului si schimbare lina a treptelor.', 'efectuata', 9, 5, 6),
(120, '2026-12-12 10:00:00', 60, 'Nesatisfăcător', 'Neacordare de prioritate corectata de instructor; necesare exercitii in intersectii dirijate.', 'efectuata', 11, 7, 7),
(121, '2026-12-12 17:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 13, 3, 3),
(122, '2026-12-14 11:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 12, 6, 5),
(123, '2026-12-14 11:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 15, 3, 3),
(124, '2026-12-14 14:00:00', 60, 'Bine', 'Bun control al volanului, recomandat exercitiu suplimentar la parcare cu spatele.', 'efectuata', 13, 6, 3),
(125, '2026-12-14 16:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 8, 4, 3),
(126, '2026-12-14 18:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 10, 4, 4),
(127, '2026-12-15 10:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 11, 7, 7),
(128, '2026-12-15 13:00:00', 60, 'Bine', 'Pornire buna in rampa; atentie la reducerea vitezei inainte de treceri.', 'efectuata', 6, 6, 3),
(129, '2026-12-15 15:00:00', 60, 'Foarte bine', 'Conducere preventiva in trafic aglomerat, atentie buna la pietoni.', 'efectuata', 9, 7, 6),
(130, '2026-12-15 17:00:00', 60, 'Satisfăcător', 'Mai uita semnalizarea la schimbarea benzii de circulatie.', 'efectuata', 13, 3, 3),
(131, '2026-12-16 08:00:00', 60, 'Bine', 'Adaptare corecta la viteza traficului in zona urbana.', 'efectuata', 14, 4, 4),
(132, '2026-12-16 14:00:00', 60, 'Satisfăcător', 'A franat brusc la doua treceri de pietoni, de lucrat anticiparea.', 'efectuata', 9, 7, 6),
(133, '2026-12-16 14:00:00', 60, 'Foarte bine', 'Parcare laterala executata din prima incercare.', 'efectuata', 11, 5, 7),
(134, '2026-12-19 15:00:00', 60, NULL, NULL, 'programata', 11, 7, 7),
(135, '2026-12-21 11:00:00', 60, NULL, NULL, 'programata', 5, 5, 6),
(136, '2026-12-21 11:00:00', 60, NULL, NULL, 'efectuata', 8, 4, 3),
(137, '2026-12-21 17:00:00', 60, NULL, NULL, 'programata', 10, 4, 3),
(138, '2026-12-22 15:00:00', 60, NULL, NULL, 'programata', 9, 5, 6),
(139, '2026-12-23 10:00:00', 60, NULL, NULL, 'programata', 7, 3, 4),
(140, '2026-12-23 11:00:00', 60, NULL, NULL, 'programata', 4, 3, 3),
(141, '2026-12-23 17:00:00', 60, NULL, NULL, 'programata', 13, 3, 3),
(142, '2026-12-29 10:00:00', 60, NULL, NULL, 'anulata', 5, 2, 2);

-- --------------------------------------------------------

--
-- Table structure for table `sedinta_teoretica`
--

CREATE TABLE `sedinta_teoretica` (
  `id_sedinta` int(11) NOT NULL,
  `tema` varchar(150) NOT NULL,
  `data_ora` datetime NOT NULL,
  `durata_minute` int(11) NOT NULL,
  `id_serie` int(11) NOT NULL,
  `id_sala` int(11) NOT NULL
) ;

--
-- Dumping data for table `sedinta_teoretica`
--

INSERT INTO `sedinta_teoretica` (`id_sedinta`, `tema`, `data_ora`, `durata_minute`, `id_serie`, `id_sala`) VALUES
(1, 'Semne de circulatie', '2026-12-19 18:00:00', 90, 1, 1),
(2, 'Prioritatea de trecere', '2026-12-21 18:00:00', 90, 1, 2),
(3, 'Legislatie rutiera - notiuni generale', '2026-10-06 18:00:00', 90, 2, 3),
(4, 'Semnalizare si marcaje rutiere', '2026-10-13 18:00:00', 90, 2, 3),
(5, 'Prim ajutor si conducere preventiva', '2026-10-20 18:00:00', 90, 2, 3),
(6, 'Prioritatea de trecere si depasirea', '2026-11-12 18:00:00', 90, 3, 3),
(7, 'Sanctiuni si contraventii rutiere', '2026-11-19 18:00:00', 90, 3, 3),
(8, 'Recapitulare chestionare DRPCIV', '2026-12-22 18:00:00', 90, 3, 3);

-- --------------------------------------------------------

--
-- Table structure for table `serie`
--

CREATE TABLE `serie` (
  `id_serie` int(11) NOT NULL,
  `cod_serie` varchar(30) NOT NULL,
  `data_start` date NOT NULL,
  `data_finalizare` date DEFAULT NULL
) ;

--
-- Dumping data for table `serie`
--

INSERT INTO `serie` (`id_serie`, `cod_serie`, `data_start`, `data_finalizare`) VALUES
(1, '2026-12-A', '2026-12-01', NULL),
(2, '2026-10-A', '2026-10-01', NULL),
(3, '2026-11-A', '2026-11-01', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `vehicul`
--

CREATE TABLE `vehicul` (
  `id_vehicul` int(11) NOT NULL,
  `marca` varchar(50) NOT NULL,
  `model` varchar(50) NOT NULL,
  `nr_inmatriculare` varchar(15) NOT NULL,
  `data_expirare_itp` date DEFAULT NULL,
  `data_expirare_asigurare` date DEFAULT NULL
) ;

--
-- Dumping data for table `vehicul`
--

INSERT INTO `vehicul` (`id_vehicul`, `marca`, `model`, `nr_inmatriculare`, `data_expirare_itp`, `data_expirare_asigurare`) VALUES
(1, 'Dacia', 'Logan', 'MM-01-ABC', '2027-03-15', '2027-02-01'),
(2, 'Renault', 'Clio', 'MM-02-DEF', '2026-12-28', '2027-01-10'),
(3, 'Volkswagen', 'Golf 7', 'MM-10-GOLF', '2027-06-20', '2027-05-10'),
(4, 'Skoda', 'Fabia', 'MM-11-SKD', '2026-12-26', '2027-04-01'),
(5, 'Toyota', 'Corolla', 'MM-12-TYT', '2027-09-12', '2027-01-05'),
(6, 'Honda', 'CB500F', 'MM-13-MTO', '2027-07-01', '2027-07-01'),
(7, 'MAN', 'TGL 12.220', 'MM-14-CAM', '2027-08-15', '2027-03-30');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `categorie`
--
ALTER TABLE `categorie`
  ADD PRIMARY KEY (`cod`);

--
-- Indexes for table `cont`
--
ALTER TABLE `cont`
  ADD PRIMARY KEY (`id_cont`),
  ADD UNIQUE KEY `nume_utilizator` (`nume_utilizator`);

--
-- Indexes for table `cursant`
--
ALTER TABLE `cursant`
  ADD PRIMARY KEY (`id_cursant`),
  ADD UNIQUE KEY `id_cont` (`id_cont`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `dosar_inscriere`
--
ALTER TABLE `dosar_inscriere`
  ADD PRIMARY KEY (`id_dosar`),
  ADD UNIQUE KEY `id_cursant` (`id_cursant`,`id_serie`,`cod_categorie`),
  ADD KEY `id_serie` (`id_serie`),
  ADD KEY `cod_categorie` (`cod_categorie`);

--
-- Indexes for table `examen`
--
ALTER TABLE `examen`
  ADD PRIMARY KEY (`id_examen`),
  ADD KEY `id_dosar` (`id_dosar`);

--
-- Indexes for table `indisponibilitate`
--
ALTER TABLE `indisponibilitate`
  ADD PRIMARY KEY (`id_indisponibilitate`),
  ADD KEY `id_cursant` (`id_cursant`),
  ADD KEY `id_instructor` (`id_instructor`);

--
-- Indexes for table `instructor`
--
ALTER TABLE `instructor`
  ADD PRIMARY KEY (`id_instructor`),
  ADD UNIQUE KEY `id_cont` (`id_cont`);

--
-- Indexes for table `plata`
--
ALTER TABLE `plata`
  ADD PRIMARY KEY (`id_plata`),
  ADD KEY `id_dosar` (`id_dosar`);

--
-- Indexes for table `sala`
--
ALTER TABLE `sala`
  ADD PRIMARY KEY (`id_sala`);

--
-- Indexes for table `sedinta_practica`
--
ALTER TABLE `sedinta_practica`
  ADD PRIMARY KEY (`id_sedinta`),
  ADD KEY `id_dosar` (`id_dosar`),
  ADD KEY `id_instructor` (`id_instructor`),
  ADD KEY `id_vehicul` (`id_vehicul`);

--
-- Indexes for table `sedinta_teoretica`
--
ALTER TABLE `sedinta_teoretica`
  ADD PRIMARY KEY (`id_sedinta`),
  ADD KEY `id_serie` (`id_serie`),
  ADD KEY `id_sala` (`id_sala`);

--
-- Indexes for table `serie`
--
ALTER TABLE `serie`
  ADD PRIMARY KEY (`id_serie`),
  ADD UNIQUE KEY `cod_serie` (`cod_serie`);

--
-- Indexes for table `vehicul`
--
ALTER TABLE `vehicul`
  ADD PRIMARY KEY (`id_vehicul`),
  ADD UNIQUE KEY `nr_inmatriculare` (`nr_inmatriculare`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `cont`
--
ALTER TABLE `cont`
  MODIFY `id_cont` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `cursant`
--
ALTER TABLE `cursant`
  MODIFY `id_cursant` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT for table `dosar_inscriere`
--
ALTER TABLE `dosar_inscriere`
  MODIFY `id_dosar` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `examen`
--
ALTER TABLE `examen`
  MODIFY `id_examen` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `indisponibilitate`
--
ALTER TABLE `indisponibilitate`
  MODIFY `id_indisponibilitate` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `instructor`
--
ALTER TABLE `instructor`
  MODIFY `id_instructor` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `plata`
--
ALTER TABLE `plata`
  MODIFY `id_plata` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `sala`
--
ALTER TABLE `sala`
  MODIFY `id_sala` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `sedinta_practica`
--
ALTER TABLE `sedinta_practica`
  MODIFY `id_sedinta` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `sedinta_teoretica`
--
ALTER TABLE `sedinta_teoretica`
  MODIFY `id_sedinta` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `serie`
--
ALTER TABLE `serie`
  MODIFY `id_serie` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `vehicul`
--
ALTER TABLE `vehicul`
  MODIFY `id_vehicul` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `cursant`
--
ALTER TABLE `cursant`
  ADD CONSTRAINT `cursant_ibfk_1` FOREIGN KEY (`id_cont`) REFERENCES `cont` (`id_cont`);

--
-- Constraints for table `dosar_inscriere`
--
ALTER TABLE `dosar_inscriere`
  ADD CONSTRAINT `dosar_inscriere_ibfk_1` FOREIGN KEY (`id_cursant`) REFERENCES `cursant` (`id_cursant`),
  ADD CONSTRAINT `dosar_inscriere_ibfk_2` FOREIGN KEY (`id_serie`) REFERENCES `serie` (`id_serie`),
  ADD CONSTRAINT `dosar_inscriere_ibfk_3` FOREIGN KEY (`cod_categorie`) REFERENCES `categorie` (`cod`);

--
-- Constraints for table `examen`
--
ALTER TABLE `examen`
  ADD CONSTRAINT `examen_ibfk_1` FOREIGN KEY (`id_dosar`) REFERENCES `dosar_inscriere` (`id_dosar`);

--
-- Constraints for table `indisponibilitate`
--
ALTER TABLE `indisponibilitate`
  ADD CONSTRAINT `indisponibilitate_ibfk_1` FOREIGN KEY (`id_cursant`) REFERENCES `cursant` (`id_cursant`),
  ADD CONSTRAINT `indisponibilitate_ibfk_2` FOREIGN KEY (`id_instructor`) REFERENCES `instructor` (`id_instructor`);

--
-- Constraints for table `instructor`
--
ALTER TABLE `instructor`
  ADD CONSTRAINT `instructor_ibfk_1` FOREIGN KEY (`id_cont`) REFERENCES `cont` (`id_cont`);

--
-- Constraints for table `plata`
--
ALTER TABLE `plata`
  ADD CONSTRAINT `plata_ibfk_1` FOREIGN KEY (`id_dosar`) REFERENCES `dosar_inscriere` (`id_dosar`);

--
-- Constraints for table `sedinta_practica`
--
ALTER TABLE `sedinta_practica`
  ADD CONSTRAINT `sedinta_practica_ibfk_1` FOREIGN KEY (`id_dosar`) REFERENCES `dosar_inscriere` (`id_dosar`),
  ADD CONSTRAINT `sedinta_practica_ibfk_2` FOREIGN KEY (`id_instructor`) REFERENCES `instructor` (`id_instructor`),
  ADD CONSTRAINT `sedinta_practica_ibfk_3` FOREIGN KEY (`id_vehicul`) REFERENCES `vehicul` (`id_vehicul`);

--
-- Constraints for table `sedinta_teoretica`
--
ALTER TABLE `sedinta_teoretica`
  ADD CONSTRAINT `sedinta_teoretica_ibfk_1` FOREIGN KEY (`id_serie`) REFERENCES `serie` (`id_serie`),
  ADD CONSTRAINT `sedinta_teoretica_ibfk_2` FOREIGN KEY (`id_sala`) REFERENCES `sala` (`id_sala`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
