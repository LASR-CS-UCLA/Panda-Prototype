JFLAGS =	-g

TARGETS =	PandaAddr.class \
		PandaDataCapsule.class \
		PandaAdaptorCapsule.class \
		PandaProtocol.class \
		PAGUI.class \
		CommPICThread.class \
		PA.class \
		SessionID.class \
		SessionManager.class \
		DLExtension.class \
		LoadMethodCapsule.class

.SUFFIXES: .java .class

all:	$(TARGETS)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	rm -f $(TARGETS) TAGS *.routes *.log

.java.class:
	javac $(JFLAGS) $<
