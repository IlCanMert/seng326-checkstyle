workspace "Checkstyle 13.2.0 - Strict Layered Architecture" {

  model {
    developer = person "Developer" "Runs Checkstyle."

    checkstyle = softwareSystem "Checkstyle 13.2.0" {

      unchanged = container "Original Checkstyle" {
        treeWalker = component "TreeWalker"
        abstractCheck = component "AbstractCheck"
        packageFactory = component "PackageObjectFactory"
        otherChecks = component "Other Checks (unchanged)"
      }

      refactoredSlice = container "Refactored Slice" {
        presentation = component "Presentation Layer" {
          tags "Presentation"
        }
        service = component "Service Layer" {
          tags "Service"
        }
        model = component "Model Layer" {
          tags "Model"
        }
      }
    }

    developer -> checkstyle "runs"
    presentation -> service "calls"
    service -> model "creates"
    presentation -> abstractCheck "extends"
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
    component refactoredSlice "RefactoredSlice" {
      include *
      autolayout tb
    }
    styles {
      element "Presentation" {
        background "#fff2cc"
      }
      element "Service" {
        background "#d5e8d4"
      }
      element "Model" {
        background "#f8cecc"
      }
    }
  }
}
