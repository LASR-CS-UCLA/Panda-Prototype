
TARGETS =	AdapterCapsule1.class \
		AdapterCapsule2.class \
		AdapterCapsule3.class \
		AdapterCapsule4.class \
		AdapterCapsule5.class \
		AdapterCapsule6.class \
		PandaDataCapsule.class \
		PandaAdaptorCapsule.class \
		PandaProtocol.class \
		CommPICThread.class \
		DATACapsule.class \
		PA.class \
		Protocol1.class \
		SessionID.class \
		Sessions.class \
		UAReceiver.class \
		UASender.class

.SUFFIXES: .java .class

all:	$(TARGETS) routes

tags:
	for i in $(SUBDIRS) ; do cd $$i ; make $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

routes:	Panda.config Panda.multi-node.config
	../ants-1.2/runs/makeroutes -route < Panda.config > Panda.routes
	../ants-1.2/runs/makeroutes -route < Panda.multi-node.config > Panda.multi-node.routes

clean:
	rm -f $(TARGETS) TAGS Panda.routes *.log

.java.class:
	javac $(JFLAGS) -g $<
