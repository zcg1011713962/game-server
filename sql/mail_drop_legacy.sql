-- Execute only after backup and planned maintenance. This destroys existing mail data.
DROP TABLE IF EXISTS `db_mail_global_receive`;
DROP TABLE IF EXISTS `db_mail_user`;
DROP TABLE IF EXISTS `db_mail_attachment`;
DROP TABLE IF EXISTS `db_mail_user_state`;
DROP TABLE IF EXISTS `db_mail`;
