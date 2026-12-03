// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_core_infrastructure_network",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_core_infrastructure_network",
      type: .none,
      targets: ["_core_infrastructure_network"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_core_infrastructure_network",
      dependencies: [
      ]
    )
  ]
)
