JFLAGS =	-g

TARGETS =	PingProtocol.class \
		PingCapsule.class \
		mCapsule.class \
		ModCapsule.class \
		ModCapsule2.class \
		PingApplication.class \

.SUFFIXES: .java .class

all:	$(TARGETS)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	rm -f $(TARGETS) TAGS  *.log

.java.class:
	javac $(JFLAGS) $<
