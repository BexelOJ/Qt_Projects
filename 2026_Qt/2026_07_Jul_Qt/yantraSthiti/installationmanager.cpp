#include "installationmanager.h"

#include <QVariantMap>

InstallationManager::InstallationManager(QObject *parent)
    : QObject(parent)
{
    loadInstallations();
}

void InstallationManager::loadInstallations()
{
    m_installations.clear();

    // Keep the installation display order as registered.
    m_installations.append(QVariantMap{
        {"name", "Ubuntu_Server"},
        {"ipAddress", "192.168.0.122"},
        {"status", "Unknown"}
    });

    m_installations.append(QVariantMap{
        {"name", "Matlab_Server"},
        {"ipAddress", "192.168.0.120"},
        {"status", "Unknown"}
    });

    m_installations.append(QVariantMap{
        {"name", "LDD_Server"},
        {"ipAddress", "192.168.0.130"},
        {"status", "Unknown"}
    });

    m_installations.append(QVariantMap{
        {"name", "QNX_Server"},
        {"ipAddress", "192.168.0.132"},
        {"status", "Unknown"}
    });

    m_installations.append(QVariantMap{
        {"name", "Karma_Veda"},
        {"ipAddress", "192.168.0.124"},
        {"status", "Unknown"}
    });

    m_installations.append(QVariantMap{
        {"name", "Arch_Server"},
        {"ipAddress", "192.168.0.134"},
        {"status", "Unknown"}
    });

    emit installationsChanged();
}

QVariantList InstallationManager::installations() const
{
    return m_installations;
}
