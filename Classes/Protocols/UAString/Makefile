
TARGETS =	AdapterCapsule1.class \
		AdapterCapsule2.class \
		AdapterCapsule3.class \
		AdapterCapsule4.class \
		AdapterCapsule5.class \
		AdapterCapsule6.class \
		Protocol1.class \
		Protocol1DataCapsule.class \
		UAReceiver.class \
		UASender.class

.SUFFIXES: .java .class

all:	$(TARGETS)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; make $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	rm -f $(TARGETS) TAGS Panda.routes *.log

.java.class:
	javac $(JFLAGS) -g $<
