ALTER TABLE geocodes_city_changes ADD COLUMN linked_code varchar(10) DEFAULT NULL;
CREATE INDEX IDX_CITY_CHANGES_LINKED_CODE on geocodes_city_changes ( linked_code ASC );
