-- Réinitialisation de la base de données
-- ATTENTION : suppression de toutes les données
-- À utiliser en développement uniquement

DROP DATABASE IF EXISTS reservations;

CREATE DATABASE reservations
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE reservations;