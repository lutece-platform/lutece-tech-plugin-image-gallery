-- liquibase formatted sql
-- changeset galleryimage:update_db_galleryimage-2.0.0-2.1.0.sql dbms:mariadb,mysql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(1) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=database() AND TABLE_NAME='galleryimage_image' AND COLUMN_NAME='file_origin';
--
-- The name of the file store provider that holds the file of an image is kept with the image:
-- the file is read and removed through that provider, whatever the default provider has become.
--
ALTER TABLE galleryimage_image ADD COLUMN file_origin VARCHAR(255) DEFAULT NULL;

-- changeset galleryimage:update_db_galleryimage-2.0.0-2.1.0.sql-postgreSQL dbms:postgresql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(1) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=current_schema() AND TABLE_NAME='galleryimage_image' AND COLUMN_NAME='file_origin';
ALTER TABLE galleryimage_image ADD COLUMN file_origin VARCHAR(255) DEFAULT NULL;

-- changeset galleryimage:update_db_galleryimage-2.0.0-2.1.0.sql-file-without-origin
-- preconditions onFail:MARK_RAN onError:WARN
--
-- A file stored before lutece-core kept the provider of a file has no origin: the file store refuses to read it.
-- The files of the gallery images, and those files only, are given the provider that stored them (the database one).
--
UPDATE core_file SET origin = 'defaultDatabaseFileStoreProvider'
WHERE origin IS NULL AND id_file IN ( SELECT id_file FROM galleryimage_image );

-- changeset galleryimage:update_db_galleryimage-2.0.0-2.1.0.sql-file-origin
-- preconditions onFail:MARK_RAN onError:WARN
--
-- Existing images: their provider is the origin of their file. An image whose file is not in core_file (other store)
-- keeps an empty value and is read through the provider configured for the galleries. No file changes origin here:
-- the images of a gallery do not become public images.
--
UPDATE galleryimage_image SET file_origin = ( SELECT f.origin FROM core_file f WHERE f.id_file = galleryimage_image.id_file )
WHERE file_origin IS NULL;

-- changeset galleryimage:update_db_galleryimage-2.0.0-2.1.0.sql-right-plugin-name
-- preconditions onFail:MARK_RAN onError:WARN
--
-- The admin right was installed with the artifact name (plugin-galleryimage) instead of the plugin name : the back office
-- menu hides the features of the plugins that are not deployed (LUT-36134), the feature disappeared from it. Data
-- correction only : no right is given here.
--
UPDATE core_admin_right SET plugin_name = 'galleryimage' WHERE id_right = 'GALLERY_IMAGE_MANAGEMENT' AND plugin_name = 'plugin-galleryimage';
