-- TODO: Fikse indentering

-- Opprett databasen (juster navn om nødvendig)
CREATE DATABASE IF NOT EXISTS sakshåndtering;
USE sakshåndtering;

-- Opprett brukere-tabell
CREATE TABLE IF NOT EXISTS bruker (
                                      brukernavn VARCHAR(50) PRIMARY KEY,
    rolle ENUM('TESTER', 'UTVIKLER', 'LEDER') NOT NULL
    );


-- Opprett kategorier-tabell
CREATE TABLE IF NOT EXISTS kategori (
                                        kategori_id INT AUTO_INCREMENT PRIMARY KEY,
                                        kategori_navn VARCHAR(30) NOT NULL UNIQUE
    );

-- Opprett statuser-tabell
CREATE TABLE IF NOT EXISTS status (
                                      status_id INT AUTO_INCREMENT PRIMARY KEY,
                                      status_navn VARCHAR(20) NOT NULL UNIQUE,
    status_kode VARCHAR(20) NOT NULL UNIQUE
    );

-- Opprett saker-tabell (etter referansetabellene)
CREATE TABLE IF NOT EXISTS saker (
                                     saks_id INT AUTO_INCREMENT PRIMARY KEY,
                                     tittel VARCHAR(100) NOT NULL,
    beskrivelse TEXT,
    prioritet TEXT NOT NULL,
    kategori_id INT NOT NULL,
    status_id INT NOT NULL,
    reporter VARCHAR(50) NOT NULL,
    mottaker VARCHAR(50),
    opprettet TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    oppdatert TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    utviklerkommentar TEXT,
    tester_tilbakemelding TEXT,
    FOREIGN KEY (reporter) REFERENCES bruker(brukernavn),
    FOREIGN KEY (mottaker) REFERENCES bruker(brukernavn),

    FOREIGN KEY (kategori_id) REFERENCES kategori(kategori_id),
    FOREIGN KEY (status_id) REFERENCES status(status_id)
    );
-- Sett inn referansedata

INSERT INTO kategori (kategori_navn) VALUES
                                         ('UI-feil'),
                                         ('Backend-feil'),
                                         ('Funksjonsforespørsel');

INSERT INTO status (status_navn, status_kode) VALUES
                                                  ('Innsendt', 'INNSENDT'),
                                                  ('Tildelt', 'TILDELT'),
                                                  ('Pågår', 'PÅGÅR'),
                                                  ('Rettet', 'RETTET'),
                                                  ('Løst', 'LØST'),
                                                  ('Test mislyktes', 'TEST_MISLYKTES'),
                                                  ('Lukket', 'LUKKET');

-- Sett inn eksempelbrukere
INSERT INTO bruker (brukernavn, rolle) VALUES
                                           ('tester1', 'TESTER'),
                                           ('tester2', 'TESTER'),
                                           ('utvikler1', 'UTVIKLER'),
                                           ('utvikler2', 'UTVIKLER'),
                                           ('leder1', 'LEDER');

-- Sett inn eksempelsaker
INSERT INTO saker (tittel, beskrivelse, prioritet, kategori_id, status_id, reporter, mottaker) VALUES
                                                                                                      ('Feil i påloggingsskjerm', 'Knappen fungerer ikke på mobil', 'LAV', 1, 1, 'tester1', NULL),
                                                                                                      ('Server feiler under høy belastning', '500-feil ved 1000 brukere', 'HØY', 2, 2, 'tester2', 'utvikler1'),
                                                                                                      ('Ny funksjon: Eksport til PDF', 'Kunder ønsker PDF-eksport', 'MIDDELS', 3, 3, 'tester1', 'utvikler2');

-- Opprett indekser for bedre ytelse
CREATE INDEX idx_saker_reporter ON saker(reporter);
CREATE INDEX idx_saker_mottaker ON saker(mottaker);
CREATE INDEX idx_saker_status ON saker(status_id);
CREATE INDEX idx_saker_kategori ON saker(kategori_id);

-- Vis tabeller for å verifisere
SHOW TABLES;

-- Eksempelspørring for å verifisere data
SELECT s.saks_id, s.tittel, k.kategori_navn, st.status_navn,
       s.reporter, s.mottaker, s.opprettet
FROM saker s
         JOIN kategori k ON s.kategori_id = k.kategori_id
         JOIN status st ON s.status_id = st.status_id;