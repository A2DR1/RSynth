.PHONY: rserve z3 Test2 Test3 Test4 Test5 Test6 Test7 Test8 Test9

rserve:
	Rscript server.r
 
z3:
	export LD_LIBRARY_PATH=z3/$(shell uname -m);\
	mvn install:install-file \
	-Dfile=z3/$(shell uname -m)/com.microsoft.z3.jar \
	-DgroupId=com.microsoft \
	-DartifactId=z3 \
	-Dversion=4.12.2 \
	-Dpackaging=jar \
	-DgeneratePom=true

# pa0
Test1:
	mvn compile exec:exec -Dexec.mainClass="edu.umich.rsyn.pa0.$@"

# pa1
Test2 Test3:
	mvn compile exec:exec -Dexec.mainClass="edu.umich.rsyn.pa1.$@"

# pa2
Test4 Test5 Test6 Test7:
	LD_LIBRARY_PATH=z3/$(shell uname -m) mvn compile exec:exec -Dexec.mainClass="edu.umich.rsyn.pa2.$@"

# pa3
Test8 Test9:
	LD_LIBRARY_PATH=z3/$(shell uname -m) mvn compile exec:exec -Dexec.mainClass="edu.umich.rsyn.pa3.$@"
