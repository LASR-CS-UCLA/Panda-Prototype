JFLAGS =	-g

TARGETS =	PlanHashCapsule.class \
		UserPlan.class \
		UserPlanProtocol.class

.SUFFIXES: .java .class

all:	$(TARGETS)

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	rm -f $(TARGETS) TAGS *.routes *.log

.java.class:
	javac $(JFLAGS) $<
