ALTER TABLE submissions ADD COLUMN input_format varchar(16) NOT NULL DEFAULT 'JSON' CHECK(input_format IN ('JSON','TYPED_TUPLE','TYPED_VALUE'));
