SUBDIRS = `find . -type d ! -name "." ! -name "CVS" -print -prune`

all:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	find . -name CVS -prune -o -name "*.java" -print | etags -

clean:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	rm -f TAGS
