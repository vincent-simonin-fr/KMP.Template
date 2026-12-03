// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "_app",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "_app",
      type: .none,
      targets: ["_app"]
    )
  ],
  dependencies: [
  ],
  targets: [
    .target(
      name: "_app",
      dependencies: [
      ]
    )
  ]
)
