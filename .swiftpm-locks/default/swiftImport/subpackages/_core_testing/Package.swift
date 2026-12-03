// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_core_testing",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_core_testing",
      type: .none,
      targets: ["_core_testing"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_core_testing",
      dependencies: [
      ]
    )
  ]
)
