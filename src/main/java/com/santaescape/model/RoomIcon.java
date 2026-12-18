package com.santaescape.model;

/**
 * [Model] 공간에 붙일 수 있는 그림 종류.
 * 게임 쪽(src/data/roomIcons.js)의 그림 이름과 똑같이 맞춰야 한다.
 */
public enum RoomIcon {

    SOFA("sofa", "소파", "🛋️"),
    POT("pot", "냄비", "🍲"),
    BED("bed", "침대", "🛏️"),
    DOOR("door", "문", "🚪"),
    TREE("tree", "트리", "🎄"),
    WAVE("wave", "욕실", "🛁"),
    STAR("star", "별", "⭐"),
    BOX("box", "상자", "📦");

    private final String code;
    private final String label;
    /** 관리 화면에서 그림 대신 보여 줄 이모지 */
    private final String emoji;

    RoomIcon(String code, String label, String emoji) {
        this.code = code;
        this.label = label;
        this.emoji = emoji;
    }

    /** JSP에서 ${icon.code} 로 읽을 수 있도록 getter 이름으로 만든다 */
    public String getCode() { return code; }
    public String getLabel() { return label; }
    public String getEmoji() { return emoji; }

    /** code 문자열로 찾기. 모르는 값이면 상자 그림으로 대신한다(화면이 깨지지 않게). */
    public static RoomIcon fromCode(String code) {
        for (RoomIcon icon : values()) {
            if (icon.code.equals(code)) {
                return icon;
            }
        }
        return BOX;
    }

    /** 입력 검증용 정규식: sofa|pot|bed|... */
    public static final String PATTERN = "sofa|pot|bed|door|tree|wave|star|box";
}
