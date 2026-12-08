ALTER TABLE organisation ADD CONSTRAINT organisation_required_nonblank CHECK (
    length(trim(name)) > 0 AND length(trim(hr_name)) > 0 AND
    length(trim(hr_email)) > 0 AND length(trim(hr_phone)) > 0 AND
    length(trim(address_line)) > 0 AND length(trim(city)) > 0 AND
    length(trim(country)) > 0 AND version >= 0
);
CREATE UNIQUE INDEX organisation_name_uq ON organisation (lower(trim(name)));
