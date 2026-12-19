import QtQuick
import QtQuick.Controls
import QtQuick.Layouts

ApplicationWindow {

    id: root

    visible: true

    width: 1200
    height: 750

    minimumWidth: 360
    minimumHeight: 600

    title: "YantraSthiti"

    color: "#101318"

    ScrollView {

        anchors.fill: parent

        clip: true

        ScrollBar.vertical.policy: ScrollBar.AsNeeded
        contentWidth: availableWidth

       // Item {

         //   width: root.width
          //  height: mainLayout.height + 48
        //-------------------------------------------
        // Main layout
        //-------------------------------------------

        ColumnLayout {
            id: mainLayout
/*
            anchors.left: parent.left
            anchors.right: parent.right
            anchors.top: parent.top

            anchors.leftMargin: 24
            anchors.rightMargin: 24
            anchors.topMargin: 24
*/
            width: parent.width - 48
            x: 24
            y: 24

            spacing: 20

            //-------------------------------------------
            // Header
            //-------------------------------------------

            RowLayout {

                Layout.fillWidth: true

                Image {

                    source: "qrc:/qt/qml/yantraSthiti/images/YantraSthiti_Logo.png"

                    Layout.preferredWidth: 48
                    Layout.preferredHeight: 48

                    fillMode: Image.PreserveAspectFit
                }

                Label {
                    text: "YantraSthiti"

                    color: "white"

                    font.pixelSize: 30
                    font.bold: true
             }

                Item {
                    Layout.fillWidth: true
                }

                Label {
                    text: "● " + apiClient.connectionStatus

                    color: apiClient.connectionStatus === "Connected"
                           ? "#55d68a"
                           : "#ef5350"

                    font.pixelSize: 16
                }
            }


            //-------------------------------------------
            // Backend configuration
            //-------------------------------------------

            ColumnLayout {

                Layout.fillWidth: true
                spacing: 8

                Label {
                    text: "Backend Configuration"
                    color: "#8f98a8"
                    font.pixelSize: 14
                }

                RowLayout {

                    Layout.fillWidth: true
                    spacing: 8

                    TextField {
                        id: backendUrlField

                        Layout.fillWidth: true

                        text: apiClient.baseUrl
                        placeholderText: "http://server-ip:8081"

                        color: "white"
                        font.pixelSize: 14

                        background: Rectangle {
                            color: "#1b2028"
                            radius: 6
                            border.color: "#394352"
                        }
                    }

                    Button {
                        text: "Apply"

                        onClicked: {
                            if (apiClient.setBaseUrl(
                                    backendUrlField.text)) {
                                backendMessage.text =
                                        "Backend configuration updated."
                                backendMessage.color = "#55d68a"
                            } else {
                                backendMessage.text =
                                        "Invalid backend URL."
                                backendMessage.color = "#ef5350"
                            }
                        }
                    }

                    Button {
                        text: "Reset"

                        onClicked: {
                            apiClient.resetBaseUrl()
                            backendUrlField.text = apiClient.baseUrl
                            backendMessage.text =
                                    "Default backend restored."
                            backendMessage.color = "#55d68a"
                        }
                    }
                }

                Label {
                    id: backendMessage

                    text: "Current backend: " + apiClient.baseUrl
                    color: "#8f98a8"
                    font.pixelSize: 12

                    wrapMode: Text.Wrap
                    Layout.fillWidth: true
                }
            }

            Connections {
                target: apiClient

                function onBaseUrlChanged() {
                    backendUrlField.text = apiClient.baseUrl
                    backendMessage.text =
                            "Current backend: " + apiClient.baseUrl
                }

                function onRequestFailed(message) {
                    backendMessage.text = message
                    backendMessage.color = "#ef5350"
                }
            }

            //-------------------------------------------
            // Server selector
            //-------------------------------------------

            ColumnLayout {

                Layout.fillWidth: true

                spacing: 8

                Label {
                    text: "Server"

                    color: "#8f98a8"

                    font.pixelSize: 14
                }

                ComboBox {
                    id: serverComboBox

                    Layout.fillWidth: true

                    model: apiClient.servers

                    textRole: "deviceName"
                    valueRole: "serverId"

                    font.pixelSize: 16

                    onActivated: {
                        apiClient.selectServer(currentValue)
                    }
                }
            }

        //-------------------------------------------
        // Server information
        //-------------------------------------------

        ColumnLayout {

            Layout.fillWidth: true

            spacing: 4

            Label {

                text: apiClient.serverName

                color: "white"

                font.pixelSize: 24
                font.bold: true
            }

            Label {

                text: apiClient.ip

                color: "#8f98a8"

                font.pixelSize: 15
            }
        }

        //-------------------------------------------
        // Metrics
        //-------------------------------------------

        GridLayout {

            id: metricsLayout

            Layout.fillWidth: true

            columns: root.width >= 700 ? 3 : 1

            rowSpacing: 12
            columnSpacing: 12

            MetricCard {
                title: "CPU"
                metricValue: apiClient.cpu

                Layout.fillWidth: true
                Layout.preferredHeight: 140
            }

            MetricCard {
                title: "RAM"
                metricValue: apiClient.ram

                Layout.fillWidth: true
                Layout.preferredHeight: 140
            }

            MetricCard {
                title: "DISK"
                metricValue: apiClient.disk

                Layout.fillWidth: true
                Layout.preferredHeight: 140
            }
        }

        //-------------------------------------------
        // CPU graph
        //-------------------------------------------

        MetricGraph {

            Layout.fillWidth: true
            Layout.preferredHeight: 220

            title: "CPU Usage"
        }

        //-------------------------------------------
        // RAM graph
        //-------------------------------------------

        MetricGraph {

               Layout.fillWidth: true
               Layout.preferredHeight: 220

               title: "RAM Usage"
           }
    }
        }
}


