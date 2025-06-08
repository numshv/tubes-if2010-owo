MVN := mvn
JFX_VERSION := 17.0.1
PROJECT_NAME := owo-logistics
JAR_VERSION := 1.0
JAR_NAME := $(PROJECT_NAME)-$(JAR_VERSION).jar
JFX_SDK_DIR := javafx-sdk-$(JFX_VERSION)
PATH_TO_FX := $(JFX_SDK_DIR)/lib

# Check device's OS
JFX_PLATFORM := linux
ifeq ($(shell uname -s),Darwin)
	JFX_PLATFORM = osx
else ifeq ($(OS),Windows_NT)
	JFX_PLATFORM = win
endif

JFX_SDK_URL := "https://download2.gluonhq.com/openjfx/$(JFX_VERSION)/openjfx-$(JFX_VERSION)_$(JFX_PLATFORM)-x64_bin-sdk.zip"
JFX_MODULES := javafx.controls,javafx.fxml

.PHONY: all setup compile package run run-jar test clean help

.DEFAULT_GOAL := help

all: package

setup: .setup.stamp

.setup.stamp:
	@if [ ! -d "$(JFX_SDK_DIR)" ]; then \
		echo "--- JavaFX SDK not found. Downloading for $(JFX_PLATFORM)... ---"; \
		curl -L -o javafx-sdk.zip "$(JFX_SDK_URL)"; \
		unzip -o javafx-sdk.zip; \
		rm javafx-sdk.zip; \
	else \
		echo "--- JavaFX SDK already exists. ---"; \
	fi
	@touch .setup.stamp

compile: setup
	@echo "--- Compiling project source... ---"
	$(MVN) compile

package: setup
	@echo "--- Packaging application into a runnable JAR... ---"
	$(MVN) clean package -Dmaven.test.failure.ignore=true

run: setup
	@echo "--- Running application via Maven plugin... ---"
	$(MVN) javafx:run

run-jar:
	@echo "--- Running packaged JAR: $(JAR_NAME) ---"
	java --module-path "$(PATH_TO_FX)" --add-modules $(JFX_MODULES) -jar target/$(JAR_NAME)

test: setup
	@echo "--- Running tests in headless mode... ---"
	$(MVN) test -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw

clean:
	@echo "--- Cleaning project workspace... ---"
	$(MVN) clean
	@rm -rf $(JFX_SDK_DIR) javafx-sdk.zip .setup.stamp

help:
	@echo "Makefile for O.W.C.A. Logistics"
	@echo "---------------------------------"
	@echo "Usage: make [target]"
	@echo
	@echo "Available targets:"
	@echo "  all        Cleans and packages the application into a runnable JAR."
	@echo "  setup      Downloads and sets up the required JavaFX SDK for your OS."
	@echo "  compile    Compiles the project's source code without packaging."
	@echo "  package    Builds the runnable JAR file in the 'target' directory."
	@echo "  run        Runs the application using the Maven plugin (for development)."
	@echo "  run-jar    Runs the packaged JAR file from the 'target' directory."
	@echo "  test       Runs all project tests in a headless environment."
	@echo "  clean      Removes all build artifacts and the JavaFX SDK."
	@echo "  help       Displays this help message."