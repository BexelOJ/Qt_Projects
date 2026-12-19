#include <QGuiApplication>
#include <QQmlApplicationEngine>
#include <QQmlContext>
#include <QCoreApplication>

#include "apiclient.h"
#include "installationmanager.h"

int main(int argc, char *argv[])
{
    qputenv("QT_IM_MODULE",
            QByteArray("qtvirtualkeyboard"));

    QGuiApplication app(argc, argv);

    // Application identity for persistent QSettings.
    QCoreApplication::setOrganizationName("EILabs");
    QCoreApplication::setOrganizationDomain("eilabs.com");
    QCoreApplication::setApplicationName("YantraSthiti");

    // API client
    ApiClient apiClient;

    // Installation manager
    InstallationManager installationManager;

    // QML engine
    QQmlApplicationEngine engine;

    // Expose C++ objects to QML
    engine.rootContext()->setContextProperty(
        "apiClient",
        &apiClient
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

    engine.loadFromModule(
        "yantraSthiti",
        "Main"
        );

    if (engine.rootObjects().isEmpty())
        return -1;

    // Start asynchronous API communication.
    apiClient.fetchServers();

    return app.exec();
}

