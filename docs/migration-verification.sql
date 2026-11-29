-- Doctor verification: migration for an EXISTING database (run once: mysql -u root -p healthdb < migration-verification.sql)
USE healthdb;

ALTER TABLE professional_profiles
  ADD COLUMN verification_status ENUM('PENDING','VERIFIED','REJECTED') NOT NULL DEFAULT 'PENDING',
  ADD COLUMN verified_at         DATETIME NULL,
  ADD COLUMN verified_by         INT UNSIGNED NULL,
  ADD COLUMN rejection_reason    VARCHAR(255) NULL,
  ADD CONSTRAINT fk_prof_verified_by FOREIGN KEY (verified_by) REFERENCES users(user_id) ON DELETE SET NULL;

-- verified_at / verified_by hold the time and admin of the LAST decision (approve or reject).

-- Doctors that already exist keep working: they are treated as verified.
UPDATE professional_profiles SET verification_status='VERIFIED', verified_at=NOW() WHERE verification_status='PENDING';
