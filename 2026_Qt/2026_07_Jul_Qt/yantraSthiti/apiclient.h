#ifndef APICLIENT_H
#define APICLIENT_H

#include <QObject>
#include <QString>
#include <QVariantList>
#include <QNetworkAccessManager>

#include <QJsonDocument>
#include <functional>

class ApiClient : public QObject
{
    Q_OBJECT

    Q_PROPERTY(QString baseUrl
                   READ baseUrl
                       NOTIFY baseUrlChanged)

    Q_PROPERTY(QVariantList servers
                   READ servers
                       NOTIFY serversChanged)

    Q_PROPERTY(qint64 selectedServerId
                   READ selectedServerId
                       NOTIFY selectedServerChanged)

    Q_PROPERTY(QString serverName
                   READ serverName
                       NOTIFY serverChanged)

    Q_PROPERTY(QString ip
                   READ ip
                       NOTIFY serverChanged)

    Q_PROPERTY(double cpu
                   READ cpu
                       NOTIFY metricsChanged)

    Q_PROPERTY(double ram
                   READ ram
                       NOTIFY metricsChanged)

    Q_PROPERTY(double disk
                   READ disk
                       NOTIFY metricsChanged)

    Q_PROPERTY(QVariantList metrics
                   READ metrics
                       NOTIFY metricsChanged)

    Q_PROPERTY(QVariantList alerts
                   READ alerts
                       NOTIFY alertsChanged)

    Q_PROPERTY(QString connectionStatus
                   READ connectionStatus
                       NOTIFY connectionStatusChanged)

public:

    explicit ApiClient(QObject *parent = nullptr);

    QVariantList servers() const;

    qint64 selectedServerId() const;

    QString serverName() const;
    QString ip() const;

    double cpu() const;
    double ram() const;
    double disk() const;

    QVariantList metrics() const;
    QVariantList alerts() const;

    QString connectionStatus() const;

    QString baseUrl() const;

    Q_INVOKABLE bool setBaseUrl(const QString &url);

    Q_INVOKABLE void resetBaseUrl();


    Q_INVOKABLE void fetchServers();

    Q_INVOKABLE void selectServer(qint64 serverId);

    Q_INVOKABLE void fetchMetrics();

    Q_INVOKABLE void fetchActiveAlerts();

    Q_INVOKABLE void resolveAlert(qint64 alertId);

signals:

    void baseUrlChanged();
    void serversChanged();
    void selectedServerChanged();
    void serverChanged();
    void metricsChanged();
    void alertsChanged();
    void connectionStatusChanged();

    void requestFailed(const QString &message);

private:

    void sendGetRequest(
        const QString &endpoint,
        const std::function<void(const QJsonDocument &)> &callback
        );

    void updateConnectionStatus(bool connected);

    QNetworkAccessManager m_networkManager;

    QString m_baseUrl;

    QVariantList m_servers;
    QVariantList m_metrics;
    QVariantList m_alerts;

    qint64 m_selectedServerId = -1;

    QString m_serverName;
    QString m_ip;

    double m_cpu = 0.0;
    double m_ram = 0.0;
    double m_disk = 0.0;

    QString m_connectionStatus = "Disconnected";
};

#endif // APICLIENT_H