JFLAGS =	-g

TARGETS =	AdaptorCapsule1.class \
		AdaptorCapsule2.class \
		Prototftp.class \
		PrototftpDataCapsule.class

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
