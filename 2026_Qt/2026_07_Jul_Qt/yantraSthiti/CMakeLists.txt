cmake_minimum_required(VERSION 3.16)

project(yantraSthiti VERSION 0.1 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(Qt6 REQUIRED COMPONENTS Quick Network)

qt_standard_project_setup(REQUIRES 6.10)

# ---------------------------------------------------
# Content of downloaded design from Figma to Qt or similar
# ---------------------------------------------------
if (EXISTS "${CMAKE_CURRENT_LIST_DIR}/importedcontent/CMakeLists.txt")
    add_subdirectory(${CMAKE_CURRENT_LIST_DIR}/importedcontent)
endif()

# ---------------------------------------------------
# Executable
# ---------------------------------------------------
qt_add_executable(YantraSthiti
    main.cpp
    databasemanager.cpp
    databasemanager.h
)

# ---------------------------------------------------
# QML module
# ---------------------------------------------------
qt_add_qml_module(YantraSthiti
    URI yantraSthiti
    QML_FILES
        Main.qml
        MetricCard.qml
        MetricGraph.qml

    SOURCES
        databasemanager.h
        databasemanager.cpp
        installationmanager.h
        installationmanager.cpp

    RESOURCES
        images/YantraSthiti_Logo.png
        backend/src/main/java/com/eilabs/yantrasthiti/dto/MetricRequest.java
        backend/src/main/java/com/eilabs/yantrasthiti/dto/AlertRequest.java
)

# ---------------------------------------------------
# Android
# ---------------------------------------------------
if(ANDROID)
    set_target_properties(YantraSthiti PROPERTIES
        QT_ANDROID_PACKAGE_SOURCE_DIR
            "${CMAKE_CURRENT_SOURCE_DIR}/android"

        QT_ANDROID_APP_NAME
            "YantraSthiti"

        QT_ANDROID_APP_ICON
            "@mipmap/ic_launcher"
    )
endif()

# ---------------------------------------------------
# Application properties
# ---------------------------------------------------
# Qt for iOS sets MACOSX_BUNDLE_GUI_IDENTIFIER automatically since Qt 6.1.
# If you are developing for iOS or macOS you should consider setting an
# explicit, fixed bundle identifier manually though.
set_target_properties(YantraSthiti PROPERTIES
#    MACOSX_BUNDLE_GUI_IDENTIFIER com.example.appyantraSthiti
    MACOSX_BUNDLE_BUNDLE_VERSION ${PROJECT_VERSION}
    MACOSX_BUNDLE_SHORT_VERSION_STRING ${PROJECT_VERSION_MAJOR}.${PROJECT_VERSION_MINOR}
    MACOSX_BUNDLE TRUE
    WIN32_EXECUTABLE TRUE
)

# ---------------------------------------------------
# Libraries
# ---------------------------------------------------
target_link_libraries(YantraSthiti
    PRIVATE
        Qt6::Quick
        Qt6::Sql
)


# ---------------------------------------------------
# YantraSthiti - Backend, Database and Documentation
# These files are visible in Qt Creator only.
# They are NOT compiled as part of the Qt application.
# ---------------------------------------------------

file(GLOB_RECURSE YANTRASTHITI_BACKEND_FILES
    CONFIGURE_DEPENDS
        "${CMAKE_CURRENT_SOURCE_DIR}/backend/*"
)

file(GLOB_RECURSE YANTRASTHITI_DATABASE_FILES
    CONFIGURE_DEPENDS
        "${CMAKE_CURRENT_SOURCE_DIR}/database/*"
)

file(GLOB_RECURSE YANTRASTHITI_DOCUMENTATION_FILES
    CONFIGURE_DEPENDS
        "${CMAKE_CURRENT_SOURCE_DIR}/docs/*"
)

set_source_files_properties(
    ${YANTRASTHITI_BACKEND_FILES}
    ${YANTRASTHITI_DATABASE_FILES}
    ${YANTRASTHITI_DOCUMENTATION_FILES}
    PROPERTIES HEADER_FILE_ONLY TRUE
)

target_sources(YantraSthiti PRIVATE
    ${YANTRASTHITI_BACKEND_FILES}
    ${YANTRASTHITI_DATABASE_FILES}
    ${YANTRASTHITI_DOCUMENTATION_FILES}
)


# ---------------------------------------------------
# Install
# ---------------------------------------------------
install(TARGETS YantraSthiti
    BUNDLE DESTINATION .
    LIBRARY DESTINATION ${CMAKE_INSTALL_LIBDIR}
    RUNTIME DESTINATION ${CMAKE_INSTALL_BINDIR}
)
