SRC_DIR := src
OUT_DIR := out
MAIN := Main
SOURCES := $(shell find $(SRC_DIR) -name '*.java')

.PHONY: all run clean

all: $(OUT_DIR)/.compiled

$(OUT_DIR)/.compiled: $(SOURCES)
	@mkdir -p $(OUT_DIR)
	javac -d $(OUT_DIR) $(SOURCES)
	@touch $(OUT_DIR)/.compiled

run: all
	java -cp $(OUT_DIR) $(MAIN)

clean:
	rm -rf $(OUT_DIR)
