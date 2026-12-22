-- Required for saving full process-history JSON and long exception details.
ALTER TABLE `user_config`
  MODIFY COLUMN `config_param` LONGTEXT NULL;

ALTER TABLE `exception_log`
  MODIFY COLUMN `exc_message` TEXT NULL;
