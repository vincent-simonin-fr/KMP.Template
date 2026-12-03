// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_core_infrastructure_datastore",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_core_infrastructure_datastore",
      type: .none,
      targets: ["_core_infrastructure_datastore"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_core_infrastructure_datastore",
      dependencies: [
      ]
    )
  ]
)
