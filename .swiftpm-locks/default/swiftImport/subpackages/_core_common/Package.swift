// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_core_common",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_core_common",
      type: .none,
      targets: ["_core_common"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_core_common",
      dependencies: [
      ]
    )
  ]
)
