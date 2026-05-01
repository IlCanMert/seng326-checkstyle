workspace "Checkstyle 13.2.0 - Strict Layered Architecture" {

    model {
        developer = person "Developer" "Runs Checkstyle to analyze Java source code."

        checkstyle = softwareSystem "Checkstyle 13.2.0" "Static code analysis tool for Java." {

            unchanged = container "Original Checkstyle" "Unchanged components of the system." {
                treeWalker = component "TreeWalker" "Walks the AST and delegates to checks."
                abstractCheck = component "AbstractCheck" "Base class for all checks."
                packageFactory = component "PackageObjectFactory" "Creates check instances by name."
                otherChecks = component "Other Checks" "coding, naming, whitespace, etc. (unchanged)"
            }

            refactoredSlice = container "Refactored Slice (Strict Layered)" "Metrics and Size Violations checks refactored into 3 layers." {

                presentation = component "Presentation Layer" "Handles token visiting and violation reporting. Calls Service layer only." {
                    tags "Presentation"
                }

                service = component "Service Layer" "Contains business logic and calculations. Depends on Model layer only." {
                    tags "Service"
                }

                model = component "Model Layer" "Pure data holders (MetricResult, SizeResult). No dependencies." {
                    tags "Model"
                }
            }
        }

        javaFile = element "Java Source File" "The .java file being analyzed."
        configFile = element "Config File" "metrics-config.xml"

        developer -> checkstyle "runs"
        checkstyle -> javaFile "analyzes"
        checkstyle -> configFile "reads"

        presentation -> service "calls"
        service -> model "creates/uses"
        presentation -> abstractCheck "extends"
        presentation -> treeWalker "registered via PackageObjectFactory"
    }

    views {
        systemContext checkstyle "SystemContext" {
            include *
            autolayout lr
        }

        container checkstyle "Containers" {
            include *
            autolayout lr
        }

        component refactoredSlice "RefactoredSliceComponents" {
            include *
            autolayout tb
        }

        styles {
            element "Presentation" {
                background "#fff2cc"
                color "#000000"
            }
            element "Service" {
                background "#d5e8d4"
                color "#000000"
            }
            element "Model" {
                background "#f8cecc"
                color "#000000"
            }
            element "Person" {
                shape Person
                background "#08427b"
                color "#ffffff"
            }
        }
    }
}
