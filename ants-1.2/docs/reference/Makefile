# 
#  $Id: Makefile,v 1.2 1999/07/16 18:10:13 ferreria Exp $
#  
#  Copyright 1996 Massachusetts Institute of Technology
# 
#  Permission to use, copy, modify, distribute, and sell this software and
#  its documentation for any purpose is hereby granted without fee, provided
#  that the above copyright notice appear in all copies and that both that
#  copyright notice and this permission notice appear in supporting
#  documentation, and that the name of M.I.T. not be used in advertising or
#  publicity pertaining to distribution of the software without specific,
#  written prior permission.  M.I.T. makes no representations about the
#  suitability of this software for any purpose.  It is provided "as is"
#  without express or implied warranty.
# 

#
# add your own here
#

PACKAGES = ants ants.wrapper utils

SUBDIRS = `find . -type d ! -name "." ! -name "CVS" -print -prune`

all:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	if [ ! -f javadoc.output ] ; then \
	  javadoc $(PACKAGES) > javadoc.output ; \
          rm -f index.html; ln -s packages.html index.html ; \
	  ln -s ../images ; \
	fi

tags:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done

clean:
	for i in $(SUBDIRS) ; do cd $$i ; $(MAKE) $@ ; cd .. ; done
	rm -f *.html javadoc.output images TAGS
