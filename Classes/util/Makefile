TARGETS =

JFLAGS = 	-g

.SUFFIXES: .java .class

all:	$(TARGETS)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	rm -f $(TARGETS)

.java.class:
	javac $(JFLAGS) $<
