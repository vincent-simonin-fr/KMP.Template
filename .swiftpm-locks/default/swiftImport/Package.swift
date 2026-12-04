// swift-tools-version: 5.9
import PackageDescription
let package = Package(
  name: "KotlinMultiplatformLinkedPackage",
  platforms: [
    .iOS("15.0")
  ],
  products: [
    .library(
      name: "KotlinMultiplatformLinkedPackage",
      type: .none,
      targets: ["KotlinMultiplatformLinkedPackage"]
    )
  ],
  dependencies: [
    .package(path: "subpackages/_app"),
    .package(path: "subpackages/_core_common"),
    .package(path: "subpackages/_core_domain"),
    .package(path: "subpackages/_core_infrastructure_database"),
    .package(path: "subpackages/_core_infrastructure_datastore"),
    .package(path: "subpackages/_core_infrastructure_monitoring"),
    .package(path: "subpackages/_core_infrastructure_network"),
    .package(path: "subpackages/_core_infrastructure_repository"),
    .package(path: "subpackages/_core_testing"),
    .package(path: "subpackages/_features_home"),
    .package(path: "subpackages/_features_library"),
    .package(path: "subpackages/_features_live"),
    .package(path: "subpackages/_features_music"),
    .package(path: "subpackages/_features_search"),
    .package(path: "subpackages/_features_settings")
  ],
  targets: [
    .target(
      name: "KotlinMultiplatformLinkedPackage",
      dependencies: [
        .product(name: "_app", package: "_app"),
        .product(name: "_core_common", package: "_core_common"),
        .product(name: "_core_domain", package: "_core_domain"),
        .product(name: "_core_infrastructure_database", package: "_core_infrastructure_database"),
        .product(name: "_core_infrastructure_datastore", package: "_core_infrastructure_datastore"),
        .product(name: "_core_infrastructure_monitoring", package: "_core_infrastructure_monitoring"),
        .product(name: "_core_infrastructure_network", package: "_core_infrastructure_network"),
        .product(name: "_core_infrastructure_repository", package: "_core_infrastructure_repository"),
        .product(name: "_core_testing", package: "_core_testing"),
        .product(name: "_features_home", package: "_features_home"),
        .product(name: "_features_library", package: "_features_library"),
        .product(name: "_features_live", package: "_features_live"),
        .product(name: "_features_music", package: "_features_music"),
        .product(name: "_features_search", package: "_features_search"),
        .product(name: "_features_settings", package: "_features_settings")
      ]
    )
  ]
)
