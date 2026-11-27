ALTER TABLE geocodes_city_changes ADD COLUMN linked_code varchar(10) DEFAULT NULL;
CREATE INDEX IDX_CITY_CHANGES_LINKED_CODE on geocodes_city_changes ( linked_code ASC );
ALTER TABLE geocodes_city_changes ADD COLUMN comment varchar(1000) DEFAULT NULL;

-- History of every change event on cities, initialized with the current state of each city change
CREATE TABLE geocodes_city_history (
	   id_history SERIAL,
	   code_country varchar(10) default '' NOT NULL,
	   code varchar(10) default '' NOT NULL,
	   code_zone varchar(10) default '' NOT NULL,
	   value varchar(255) default '' NOT NULL,
	   date_validity_start DATE default '1943-01-01',
	   date_validity_end DATE default '2999-12-31',
	   value_min varchar(255) default '' NOT NULL,
	   value_min_complete varchar(255) default '' NOT NULL,
	   deprecated SMALLINT DEFAULT 0,
	   date_update TIMESTAMP NULL,
	   author varchar(255) default '' NOT NULL,
	   status varchar(50) DEFAULT '' NOT NULL,
	   linked_code varchar(10) DEFAULT NULL,
	   comment varchar(1000) DEFAULT NULL,
	   PRIMARY KEY (id_history)
);
CREATE INDEX IDX_CITY_HISTORY_CODE_DATE on geocodes_city_history ( code ASC, date_validity_start ASC );

INSERT INTO geocodes_city_history ( code_country, code, code_zone, value, date_validity_start, date_validity_end, value_min, value_min_complete, deprecated, date_update, author, status, linked_code )
SELECT code_country, code, code_zone, value, date_validity_start, date_validity_end, value_min, value_min_complete, deprecated, date_update, author, status, linked_code
FROM geocodes_city_changes
ORDER BY date_update, code;

-- Country changes are now keyed like city changes: one change per (code, date_validity_start).
-- Only the most recent history row of each key is kept.
CREATE TABLE geocodes_country_changes_new (
    code varchar(10) default '' NOT NULL,
    value varchar(255) default '' NOT NULL,
    value_min_complete varchar(255) default '' NOT NULL,
    is_attached SMALLINT DEFAULT 0,
    date_validity_start DATE default '1900-01-01',
    date_validity_end DATE default '2999-12-31',
    deprecated SMALLINT DEFAULT 0,
    date_update DATE default '1943-01-01',
    author varchar(255) default '' NOT NULL,
    status varchar(50) DEFAULT '' NOT NULL,
    id_country INT DEFAULT NULL,
    comment varchar(1000) DEFAULT NULL,
    PRIMARY KEY (code, date_validity_start)
);

INSERT INTO geocodes_country_changes_new ( code, value, value_min_complete, is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, id_country )
SELECT changes.code, changes.value, COALESCE( changes.value_min_complete, '' ), changes.is_attached, changes.date_validity_start, changes.date_validity_end, changes.deprecated, changes.date_update, changes.author, changes.status, NULLIF( changes.id_country, 0 )
FROM geocodes_country_changes AS changes
WHERE changes.id_country_history = ( SELECT MAX( latest.id_country_history ) FROM geocodes_country_changes AS latest
                                     WHERE latest.code = changes.code AND latest.date_validity_start = changes.date_validity_start );

-- Every row of the former history table is kept in the new country history table
CREATE TABLE geocodes_country_history (
    id_history SERIAL,
    code varchar(10) default '' NOT NULL,
    value varchar(255) default '' NOT NULL,
    value_min_complete varchar(255) default '' NOT NULL,
    is_attached SMALLINT DEFAULT 0,
    date_validity_start DATE default '1900-01-01',
    date_validity_end DATE default '2999-12-31',
    deprecated SMALLINT DEFAULT 0,
    date_update TIMESTAMP NULL,
    author varchar(255) default '' NOT NULL,
    status varchar(50) DEFAULT '' NOT NULL,
    id_country INT DEFAULT NULL,
    comment varchar(1000) DEFAULT NULL,
    PRIMARY KEY (id_history)
);
CREATE INDEX IDX_COUNTRY_HISTORY_ID_COUNTRY on geocodes_country_history ( id_country ASC );
CREATE INDEX IDX_COUNTRY_HISTORY_CODE_DATE on geocodes_country_history ( code ASC, date_validity_start ASC );

INSERT INTO geocodes_country_history ( code, value, value_min_complete, is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, id_country )
SELECT code, value, COALESCE( value_min_complete, '' ), is_attached, date_validity_start, date_validity_end, deprecated, date_update, author, status, NULLIF( id_country, 0 )
FROM geocodes_country_changes
ORDER BY id_country_history;

DROP TABLE geocodes_country_changes;
ALTER TABLE geocodes_country_changes_new RENAME TO geocodes_country_changes;
