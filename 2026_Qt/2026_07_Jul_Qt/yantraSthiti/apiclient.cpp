#include "apiclient.h"

#include <QNetworkRequest>
#include <QNetworkReply>
#include <QJsonArray>
#include <QJsonObject>
#include <QJsonDocument>
#include <QUrl>
#include <QDebug>
#include <QSettings>
#include <QRegularExpression>

ApiClient::ApiClient(QObject *parent)
    : QObject(parent)
{
    QSettings settings;

#ifdef Q_OS_ANDROID
    const QString defaultUrl = "http://192.168.0.129:8081";
#else
    const QString defaultUrl = "http://localhost:8081";
#endif

    m_baseUrl = settings.value(
                            "backend/baseUrl",
                            defaultUrl
                            ).toString();

    // Remove trailing slash.
    while (m_baseUrl.endsWith('/'))
        m_baseUrl.chop(1);

    qDebug() << "Backend URL:" << m_baseUrl;
}

//--------------------------------------------------
// Getters
//--------------------------------------------------

QString ApiClient::baseUrl() const
{
    return m_baseUrl;
}

bool ApiClient::setBaseUrl(const QString &url)
{
    QString newUrl = url.trimmed();

    while (newUrl.endsWith('/'))
        newUrl.chop(1);

    const QUrl parsedUrl(newUrl);

    if (!parsedUrl.isValid()
        || (parsedUrl.scheme() != "http"
            && parsedUrl.scheme() != "https")
        || parsedUrl.host().isEmpty()
        || parsedUrl.port(-1) == 0
        || parsedUrl.hasQuery()
        || parsedUrl.hasFragment()
        || !parsedUrl.userInfo().isEmpty()) {

        emit requestFailed("Invalid backend URL.");
        return false;
    }

    if (m_baseUrl == newUrl)
        return true;

    m_baseUrl = newUrl;

    QSettings settings;
    settings.setValue("backend/baseUrl", m_baseUrl);
    settings.sync();

    emit baseUrlChanged();

    // Reset data belonging to the previous backend.
    m_servers.clear();
    m_metrics.clear();
    m_alerts.clear();
    m_selectedServerId = -1;
    m_serverName.clear();
    m_ip.clear();

    emit serversChanged();
    emit metricsChanged();
    emit alertsChanged();
    emit selectedServerChanged();
    emit serverChanged();

    updateConnectionStatus(false);

    // Fetch data from the new backend.
    fetchServers();

    return true;
}

void ApiClient::resetBaseUrl()
{
#ifdef Q_OS_ANDROID
    setBaseUrl("http://192.168.0.129:8081");
#else
    setBaseUrl("http://localhost:8081");
#endif
}

QVariantList ApiClient::servers() const
{
    return m_servers;
}

qint64 ApiClient::selectedServerId() const
{
    return m_selectedServerId;
}

QString ApiClient::serverName() const
{
    return m_serverName;
}

QString ApiClient::ip() const
{
    return m_ip;
}

double ApiClient::cpu() const
{
    return m_cpu;
}

double ApiClient::ram() const
{
    return m_ram;
}

double ApiClient::disk() const
{
    return m_disk;
}

QVariantList ApiClient::metrics() const
{
    return m_metrics;
}

QVariantList ApiClient::alerts() const
{
    return m_alerts;
}

QString ApiClient::connectionStatus() const
{
    return m_connectionStatus;
}

//--------------------------------------------------
// Connection status
//--------------------------------------------------

void ApiClient::updateConnectionStatus(bool connected)
{
    const QString status =
        connected ? "Connected" : "Disconnected";

    if (m_connectionStatus != status) {
        m_connectionStatus = status;
        emit connectionStatusChanged();
    }
}

//--------------------------------------------------
// Generic GET request
//--------------------------------------------------

void ApiClient::sendGetRequest(
    const QString &endpoint,
    const std::function<void(const QJsonDocument &)> &callback)
{
    QUrl url(m_baseUrl + endpoint);

    QNetworkRequest request(url);

    request.setHeader(
        QNetworkRequest::ContentTypeHeader,
        "application/json"
        );

    QNetworkReply *reply =
        m_networkManager.get(request);

    connect(reply, &QNetworkReply::finished,
            this, [this, reply, callback]() {

                const int statusCode =
                    reply->attribute(
                             QNetworkRequest::HttpStatusCodeAttribute
                             ).toInt();

                if (reply->error() != QNetworkReply::NoError) {

                    updateConnectionStatus(false);

                    const QString error =
                        reply->errorString();

                    qWarning() << "API request failed:" << error
                               << "HTTP:" << statusCode;

                    emit requestFailed(error);

                    reply->deleteLater();
                    return;
                }

                updateConnectionStatus(true);

                const QJsonDocument document =
                    QJsonDocument::fromJson(reply->readAll());

                if (document.isNull()) {

                    emit requestFailed(
                        "Invalid JSON response from backend."
                        );

                    reply->deleteLater();
                    return;
                }

                callback(document);

                reply->deleteLater();
            });
}

//--------------------------------------------------
// Fetch servers
//--------------------------------------------------

void ApiClient::fetchServers()
{
    sendGetRequest(
        "/api/servers",
        [this](const QJsonDocument &document) {

            if (!document.isArray()) {
                emit requestFailed(
                    "Invalid server list response."
                    );
                return;
            }

            QVariantList serverList;

            for (const QJsonValue &value :
                 document.array()) {

                if (!value.isObject())
                    continue;

                serverList.append(
                    value.toObject().toVariantMap()
                    );
            }

            m_servers = serverList;

            emit serversChanged();

            qDebug() << "Servers received:"
                     << m_servers.size();

            // Select the first server automatically.

            if (!m_servers.isEmpty()) {

                const QVariantMap firstServer =
                    m_servers.first().toMap();

                selectServer(
                    firstServer.value("serverId").toLongLong()
                    );
            }
        });
}

//--------------------------------------------------
// Select server
//--------------------------------------------------

void ApiClient::selectServer(qint64 serverId)
{
    for (const QVariant &value : m_servers) {

        const QVariantMap server = value.toMap();

        if (server.value("serverId").toLongLong()
            == serverId) {

            m_selectedServerId = serverId;

            m_serverName =
                server.value("deviceName").toString();

            m_ip =
                server.value("ip").toString();

            emit selectedServerChanged();
            emit serverChanged();

            fetchMetrics();
            fetchActiveAlerts();

            return;
        }
    }

    qWarning() << "Server not found:" << serverId;
}

//--------------------------------------------------
// Fetch metrics
//--------------------------------------------------

void ApiClient::fetchMetrics()
{
    if (m_selectedServerId <= 0)
        return;

    const QString endpoint =
        QString("/api/metrics/server/%1")
            .arg(m_selectedServerId);

    sendGetRequest(
        endpoint,
        [this](const QJsonDocument &document) {

            if (!document.isArray()) {
                emit requestFailed(
                    "Invalid metrics response."
                    );
                return;
            }

            QVariantList metricList;

            for (const QJsonValue &value :
                 document.array()) {

                if (!value.isObject())
                    continue;

                metricList.append(
                    value.toObject().toVariantMap()
                    );
            }

            m_metrics = metricList;

            // Use the last returned metric as latest.
            if (!m_metrics.isEmpty()) {

                const QVariantMap latest =
                    m_metrics.last().toMap();

                m_cpu =
                    latest.value("cpuUsage").toDouble();

                m_ram =
                    latest.value("ramUsage").toDouble();

                m_disk =
                    latest.value("diskUsage").toDouble();
            }

            emit metricsChanged();

            qDebug() << "Metrics received:"
                     << m_metrics.size();

            qDebug() << "CPU:" << m_cpu
                     << "RAM:" << m_ram
                     << "DISK:" << m_disk;
        });
}

//--------------------------------------------------
// Fetch active alerts
//--------------------------------------------------

void ApiClient::fetchActiveAlerts()
{
    if (m_selectedServerId <= 0)
        return;

    const QString endpoint =
        QString("/api/alerts/server/%1")
            .arg(m_selectedServerId);

    sendGetRequest(
        endpoint,
        [this](const QJsonDocument &document) {

            if (!document.isArray()) {
                emit requestFailed(
                    "Invalid alerts response."
                    );
                return;
            }

            QVariantList alertList;

            for (const QJsonValue &value :
                 document.array()) {

                if (!value.isObject())
                    continue;

                QVariantMap alert =
                    value.toObject().toVariantMap();

                // Only unresolved alerts.
                if (alert.value("resolvedAt").isNull()) {
                    alertList.append(alert);
                }
            }

            m_alerts = alertList;

            emit alertsChanged();

            qDebug() << "Active alerts received:"
                     << m_alerts.size();
        });
}

//--------------------------------------------------
// Resolve alert
//--------------------------------------------------

void ApiClient::resolveAlert(qint64 alertId)
{
    if (alertId <= 0)
        return;

    const QString endpoint =
        QString("/api/alerts/%1/resolve")
            .arg(alertId);

    QNetworkRequest request(
        QUrl(m_baseUrl + endpoint)
        );

    QNetworkReply *reply =
        m_networkManager.sendCustomRequest(
            request,
            "PATCH"
            );

    connect(reply, &QNetworkReply::finished,
            this, [this, reply]() {

                const int statusCode =
                    reply->attribute(
                             QNetworkRequest::HttpStatusCodeAttribute
                             ).toInt();

                if (reply->error() != QNetworkReply::NoError) {

                    const QString error =
                        reply->errorString();

                    qWarning() << "Resolve alert failed:"
                               << error
                               << "HTTP:" << statusCode;

                    emit requestFailed(error);

                    reply->deleteLater();
                    return;
                }

                updateConnectionStatus(true);

                qDebug() << "Alert resolved successfully.";

                reply->deleteLater();

                fetchActiveAlerts();
            });
}

