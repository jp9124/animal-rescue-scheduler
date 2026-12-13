-- Example Wildlife Rescue (EWR) treatment database.
--
-- Reconstructed from the task list in the W23 project handout (the original
-- treatments.sql was not available). Table and column names follow the
-- original EWR schema used by TreatmentDatabase.java.
--
-- Load with:   mysql -u oop -p < treatments.sql

DROP DATABASE IF EXISTS EWR;
CREATE DATABASE EWR;
USE EWR;

DROP TABLE IF EXISTS ANIMALS;
CREATE TABLE ANIMALS (
	AnimalID		int not null AUTO_INCREMENT,
	AnimalNickname	varchar(50),
	AnimalSpecies	varchar(50),
	primary key (AnimalID)
);

INSERT INTO ANIMALS (AnimalID, AnimalNickname, AnimalSpecies) VALUES
(1, 'Loner', 'coyote'),
(2, 'Biter', 'coyote'),
(3, 'Bitter', 'coyote'),
(4, 'Pencil', 'coyote'),
(5, 'Eraser', 'coyote'),
(6, 'Annie, Oliver and Mowgli', 'fox'),
(7, 'Slinky', 'fox'),
(8, 'Spike', 'porcupine'),
(9, 'Javelin', 'porcupine'),
(10, 'Gatekeeper', 'porcupine'),
(11, 'Sunshine', 'porcupine'),
(12, 'Shadow', 'porcupine'),
(13, 'Boots', 'coyote'),
(14, 'Spin', 'coyote'),
(15, 'Spot', 'coyote');

DROP TABLE IF EXISTS TASKS;
CREATE TABLE TASKS (
	TaskID			int not null AUTO_INCREMENT,
	Description		varchar(50) not null,
	Duration		int not null,
	MaxWindow		int not null,
	primary key (TaskID)
);

INSERT INTO TASKS (TaskID, Description, Duration, MaxWindow) VALUES
(1, 'Kit feeding', 30, 2),
(2, 'Rebandage leg wound', 20, 1),
(3, 'Apply burn ointment', 10, 3),
(4, 'Administer antibiotics', 5, 1),
(5, 'Flush neck wound', 25, 1),
(6, 'Give vitamin injection', 5, 5),
(7, 'Give fluid injection', 10, 1),
(8, 'Eyedrops', 25, 1),
(9, 'Inspect broken leg', 5, 2),
(10, 'Mange treatment', 15, 4);

DROP TABLE IF EXISTS TREATMENTS;
CREATE TABLE TREATMENTS (
	TreatmentID		int not null AUTO_INCREMENT,
	AnimalID		int not null,
	TaskID			int not null,
	StartHour		int not null,
	primary key (TreatmentID),
	foreign key (AnimalID) REFERENCES ANIMALS(AnimalID) ON UPDATE CASCADE,
	foreign key (TaskID) REFERENCES TASKS(TaskID) ON UPDATE CASCADE
);

INSERT INTO TREATMENTS (TreatmentID, AnimalID, TaskID, StartHour) VALUES
-- Annie, Oliver and Mowgli (orphaned kits) are bottle fed every 2 hours
(1, 6, 1, 0),
(2, 6, 1, 2),
(3, 6, 1, 4),
(4, 6, 1, 6),
(5, 6, 1, 8),
(6, 6, 1, 10),
(7, 6, 1, 12),
(8, 6, 1, 14),
(9, 6, 1, 16),
(10, 6, 1, 18),
(11, 6, 1, 20),
(12, 6, 1, 22),
-- Loner: eyedrops at 10 PM
(13, 1, 8, 22),
-- Biter: inspect broken leg at 1 PM or 2 PM; eyedrops at 1 PM
(14, 2, 9, 13),
(15, 2, 8, 13),
-- Bitter and Pencil: vitamin injection between 1 PM and 5 PM
(16, 3, 6, 13),
(17, 4, 6, 13),
-- Eraser: flush neck wound at 1 PM
(18, 5, 5, 13),
-- Slinky: rebandage leg wound at 7 PM
(19, 7, 2, 19),
-- Spike: flush neck wound at 6 AM; antibiotics at 6 AM and 6 PM
(20, 8, 5, 6),
(21, 8, 4, 6),
(22, 8, 4, 18),
-- Javelin: eyedrops at 10 PM
(23, 9, 8, 22),
-- Gatekeeper: vitamin injection between 11 PM and 3 AM
(24, 10, 6, 23),
-- Sunshine: mange treatment between 11 PM and 2 AM
(25, 11, 10, 23),
-- Shadow: burn ointment between 11 PM and 1 AM
(26, 12, 3, 23),
-- Boots: fluid injection at 10 PM
(27, 13, 7, 22),
-- Spin and Spot: mange treatment between 1 PM and 4 PM
(28, 14, 10, 13),
(29, 15, 10, 13);
