TARGETS =	AdaptorCapsule1.class \
		AdaptorCapsule2.class \
		ProtoLFS.class \
		ProtoLFSDataCapsule.class

.SUFFIXES: .java .class

all:	$(TARGETS) libs routes

libs:
	cd lib ; $(MAKE)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; make $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

routes:	Panda.config Panda.multi-node.config
	../../../ants-1.2/runs/makeroutes -route < Panda.config > Panda.routes
	../../../ants-1.2/runs/makeroutes -route < Panda.multi-node.config > Panda.multi-node.routes


clean:
	rm -f $(TARGETS) TAGS *.routes *.log
	cd lib ; $(MAKE) clean

.java.class:
	javac $(JFLAGS) -g $<
