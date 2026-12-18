#ifndef INSTALLATIONMANAGER_H
#define INSTALLATIONMANAGER_H

#include <QObject>
#include <QVariantList>
#include <QString>

class InstallationManager : public QObject
{
    Q_OBJECT

    Q_PROPERTY(QVariantList installations
                   READ installations
                       NOTIFY installationsChanged)

public:
    explicit InstallationManager(QObject *parent = nullptr);

    QVariantList installations() const;

signals:
    void installationsChanged();

private:
    QVariantList m_installations;

    void loadInstallations();
};

#endif // INSTALLATIONMANAGER_H
