JFLAGS =	-g

TARGETS =	AdaptorCapsule0.class \
		AdaptorCapsule1.class \
		ProtoMpeg.class \
		ProtoMpegDataCapsule.class

.SUFFIXES: .java .class

all:	$(TARGETS) routes

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

routes:	Panda.multi-node.config
	../../../ants-1.2/runs/makeroutes -route < Panda.multi-node.config > Panda.multi-node.routes


clean:
	rm -f $(TARGETS) TAGS *.routes *.log

.java.class:
	javac $(JFLAGS) $<
