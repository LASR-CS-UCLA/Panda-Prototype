.SUFFIXES: .java .class

TARGETS =	PBProxy.class \
		ProtocolBender.class

JFLAGS =	-g

all:	$(TARGETS)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	rm -f $(TARGETS) UDPtrans.class

.java.class:
	javac $(JFLAGS) $<
