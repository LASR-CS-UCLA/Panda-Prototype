JFLAGS =	-g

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

all:	$(TARGETS) routes

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

routes:	Panda.config Panda.multi-node.config
	../../../ants-1.2/runs/makeroutes -route < Panda.config > Panda.routes
	../../../ants-1.2/runs/makeroutes -route < Panda.multi-node.config > Panda.multi-node.routes


clean:
	rm -f $(TARGETS) TAGS *.routes *.log

.java.class:
	javac $(JFLAGS) $<
