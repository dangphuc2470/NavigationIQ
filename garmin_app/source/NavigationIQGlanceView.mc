import Toybox.WatchUi;
import Toybox.Graphics;
import Toybox.Lang;

(:glance)
class NavigationIQGlanceView extends WatchUi.GlanceView {

    function initialize() {
        GlanceView.initialize();
    }

    function onLayout(dc as Graphics.Dc) as Void {
    }

    function onUpdate(dc as Graphics.Dc) as Void {
        var width = dc.getWidth();
        var height = dc.getHeight();
        var centerY = height / 2;

        // Clear glance area
        dc.setColor(Graphics.COLOR_TRANSPARENT, Graphics.COLOR_BLACK);
        dc.clear();

        // Text Labels (launcher icon is already rendered by the system on the left)
        var textStartX = 6;
        var textFont = Graphics.FONT_GLANCE;
        if (!(Graphics has :FONT_GLANCE)) {
            textFont = Graphics.FONT_TINY;
        }

        if (height >= 55) {
            // Two-line layout: App Name + Subtitle
            var fontH = dc.getFontHeight(textFont);
            var titleY = centerY - fontH + 2;
            var subY = centerY + 3;

            // App Name
            dc.setColor(Graphics.COLOR_WHITE, Graphics.COLOR_TRANSPARENT);
            dc.drawText(textStartX, titleY, textFont, "NavigationIQ", Graphics.TEXT_JUSTIFY_LEFT);

            // Subtitle status
            var subFont = Graphics.FONT_XTINY;
            dc.setColor(0x10B981, Graphics.COLOR_TRANSPARENT);
            dc.drawText(textStartX, subY, subFont, "Ready", Graphics.TEXT_JUSTIFY_LEFT);
        } else {
            // Compact single line layout
            var fontH = dc.getFontHeight(textFont);
            var titleY = centerY - (fontH / 2);
            dc.setColor(Graphics.COLOR_WHITE, Graphics.COLOR_TRANSPARENT);
            dc.drawText(textStartX, titleY, textFont, "NavigationIQ", Graphics.TEXT_JUSTIFY_LEFT);
        }
    }
}
