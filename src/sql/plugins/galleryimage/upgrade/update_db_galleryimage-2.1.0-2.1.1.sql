-- liquibase formatted sql
--
-- Brings a database of the released 2.1.0 to 2.1.1. These changes were first written in update_db_galleryimage-2.0.0-2.1.0.sql, after
-- 2.1.0 was built: a database already at 2.1.0 never runs a script whose target is 2.1.0 or below. The guards mark a change that is
-- already there as ran.
--

-- changeset galleryimage:update_db_galleryimage-2.1.0-2.1.1.sql-right-plugin-name
-- comment formerly update_db_galleryimage-2.0.0-2.1.0.sql-right-plugin-name
--
-- The admin right was installed with the artifact name (plugin-galleryimage) instead of the plugin name : the back office
-- menu hides the features of the plugins that are not deployed (LUT-36134), the feature disappeared from it. Data
-- correction only : no right is given here.
--
UPDATE core_admin_right SET plugin_name = 'galleryimage' WHERE id_right = 'GALLERY_IMAGE_MANAGEMENT' AND plugin_name = 'plugin-galleryimage';
