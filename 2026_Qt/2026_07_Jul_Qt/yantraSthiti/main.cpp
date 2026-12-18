
#include <QGuiApplication>
#include <QQmlApplicationEngine>
#include <QQmlContext>

#include "databasemanager.h"
#include "installationmanager.h"

int main(int argc, char *argv[])
{
    qputenv("QT_IM_MODULE", QByteArray("qtvirtualkeyboard"));

    QGuiApplication app(argc, argv);

    // Database manager
    databasemanager database;

    database.connectToDatabase();
    database.readLatestMetric();

    // Installation manager
    InstallationManager installationManager;

    // QML engine
    QQmlApplicationEngine engine;

    // Expose C++ objects to QML
    engine.rootContext()->setContextProperty(
        "database",
        &database
        );

    engine.rootContext()->setContextProperty(
        "installationManager",
        &installationManager
        );

    QObject::connect(
        &engine,
        &QQmlApplicationEngine::objectCreationFailed,
        &app,
        []() {
            QCoreApplication::exit(-1);
        },
        Qt::QueuedConnection
        );

    engine.loadFromModule("yantraSthiti", "Main");

    return app.exec();
}
