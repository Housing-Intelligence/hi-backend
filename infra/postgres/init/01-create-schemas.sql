-- Runs once on an empty PostgreSQL data volume as the POSTGRES_USER superuser.
-- One PostgreSQL server, one database and login role per service.
\getenv user_service_password USER_SERVICE_DB_PASSWORD
\getenv conversation_service_password CONVERSATION_SERVICE_DB_PASSWORD
\getenv ai_service_password AI_SERVICE_DB_PASSWORD

SELECT format('CREATE ROLE user_service_user LOGIN PASSWORD %L', :'user_service_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'user_service_user') \gexec

SELECT format('CREATE ROLE conversation_service_user LOGIN PASSWORD %L', :'conversation_service_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'conversation_service_user') \gexec

SELECT format('CREATE ROLE ai_service_user LOGIN PASSWORD %L', :'ai_service_password')
WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'ai_service_user') \gexec

SELECT 'CREATE DATABASE hi_user_db OWNER user_service_user'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'hi_user_db') \gexec

SELECT 'CREATE DATABASE hi_conversation_db OWNER conversation_service_user'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'hi_conversation_db') \gexec

SELECT 'CREATE DATABASE hi_ai_db OWNER ai_service_user'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'hi_ai_db') \gexec

GRANT CONNECT ON DATABASE hi_user_db TO user_service_user;
GRANT CONNECT ON DATABASE hi_conversation_db TO conversation_service_user;
GRANT CONNECT ON DATABASE hi_ai_db TO ai_service_user;
