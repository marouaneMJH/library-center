
DB_NAME='library_db'

install:
	@echo "[!] Start compiling ..."
	@mvn clean install
	@echo "[+] End compiling"

compile: install


connect-db:
	@echo "Connecting to the db ..."
	@sudo su - postgres
	@psql -d ${DB_NAME}


deploy: compile
	@echo "[!] Start deployment ..."
	@sudo cp fst-center-web/target/fst-center-web.war /opt/tomcat10/webapps/
	@sudo systemctl restart tomcat.service
	@echo "[+] End deployment "

all: compile deploy