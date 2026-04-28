package com.example.aifoodheritage.util;

import com.example.aifoodheritage.vo.ai.AiRecognitionResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AiFoodGuessHelper {

    private AiFoodGuessHelper() {
    }

    public static AiRecognitionResult guess(String fileName) {
        String lowerName = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        AiRecognitionResult result = new AiRecognitionResult();
        List<String> similarityFoods = new ArrayList<>();
        if (lowerName.contains("roujiamo")) {
            result.setAiName("肉夹馍");
            result.setConfidence(new BigDecimal("0.92"));
            result.setDescription("图片主体像是陕西风味肉夹馍，外层白吉馍夹入卤肉，属于常见地方传统小吃。");
            result.setFoodCategory("非遗名吃");
            result.setRegion("陕西西安");
            result.setIsHeritage(1);
            result.setIntro("肉夹馍是陕西极具代表性的传统小吃，馍香肉酥，兼具饱腹感与街头烟火气。");
            result.setHistory("其源流可追溯至古代关中地区的面食与卤肉制作传统，后逐渐成为西安城市饮食名片。");
            result.setIngredients("白吉馍、腊汁肉、青椒、香菜");
            result.setCustom("常见于回坊、市集和旅游街区，体现了关中地区便携快食与街巷饮食文化。");
            result.setProcessText("先炖制腊汁肉，再现烤白吉馍，最后将卤肉剁碎夹入饼中。");
            similarityFoods.add("腊汁肉夹馍");
            similarityFoods.add("锅盔夹辣子");
            similarityFoods.add("羊肉泡馍");
        } else if (lowerName.contains("hotpot") || lowerName.contains("chongqing")) {
            result.setAiName("重庆火锅");
            result.setConfidence(new BigDecimal("0.89"));
            result.setDescription("图片中的红油锅底和多样配菜特征明显，接近川渝地区传统火锅。");
            result.setFoodCategory("火锅川味");
            result.setRegion("重庆");
            result.setIsHeritage(0);
            result.setIntro("重庆火锅以麻辣鲜香和围炉共食著称，是巴渝地区最具代表性的城市味道之一。");
            result.setHistory("重庆火锅由码头劳动者的重口味饮食演化而来，逐渐发展为全国皆知的地域饮食符号。");
            result.setIngredients("牛油锅底、辣椒、花椒、毛肚、鸭肠");
            result.setCustom("火锅强调热闹聚餐和共享氛围，是重庆社交饮食文化的核心场景。");
            result.setProcessText("先炒香底料并熬出红油锅底，再分批涮煮各类食材。");
            similarityFoods.add("毛肚火锅");
            similarityFoods.add("串串香");
            similarityFoods.add("重庆小面");
        } else if (lowerName.contains("rice_noodle") || lowerName.contains("noodle")) {
            result.setAiName("过桥米线");
            result.setConfidence(new BigDecimal("0.88"));
            result.setDescription("图片整体呈现汤底、米线和配菜组合，更接近云南特色过桥米线。");
            result.setFoodCategory("粉面小吃");
            result.setRegion("云南蒙自");
            result.setIsHeritage(1);
            result.setIntro("过桥米线以滚烫高汤和分次烫熟食材闻名，兼具仪式感与鲜美口感。");
            result.setHistory("其起源常与蒙自书生妻子送餐的民间传说相关，后演化为云南代表性地方名食。");
            result.setIngredients("米线、鸡汤、肉片、蔬菜、鹌鹑蛋");
            result.setCustom("常用于招待亲友和家庭聚餐，体现云南饮食中的礼仪和分享传统。");
            result.setProcessText("先熬制高汤，再将切片配菜和米线依次入汤烫熟后食用。");
            similarityFoods.add("汽锅鸡");
            similarityFoods.add("饵丝");
            similarityFoods.add("破酥包");
        } else if (lowerName.contains("baozi") || lowerName.contains("dumpling")) {
            result.setAiName("狗不理包子");
            result.setConfidence(new BigDecimal("0.86"));
            result.setDescription("图片像传统蒸制面点，外观与老字号包子类食品相近。");
            result.setFoodCategory("传统面点");
            result.setRegion("天津");
            result.setIsHeritage(1);
            result.setIntro("狗不理包子是天津著名老字号面点，以皮薄馅足和褶花均匀著称。");
            result.setHistory("其技艺形成于清代，历经百余年传承后成为天津城市饮食文化的重要代表。");
            result.setIngredients("面粉、猪肉、酱油、葱姜、香油");
            result.setCustom("老天津人常在早餐和节庆场景食用包子，承载了本地早点文化和城市记忆。");
            result.setProcessText("和面发酵后包入馅料，捏出褶花并上笼蒸制成型。");
            similarityFoods.add("小笼包");
            similarityFoods.add("灌汤包");
            similarityFoods.add("煎包");
        } else {
            result.setAiName("螺蛳粉");
            result.setConfidence(new BigDecimal("0.84"));
            result.setDescription("根据画面中的汤粉和配菜特征，模型倾向识别为广西风味螺蛳粉。");
            result.setFoodCategory("粉面小吃");
            result.setRegion("广西柳州");
            result.setIsHeritage(1);
            result.setIntro("螺蛳粉以酸辣鲜香和浓郁汤底闻名，是柳州极具代表性的地方风味。");
            result.setHistory("它从柳州街边夜市发展为全国知名的特色小吃，见证了地方饮食的传播与演变。");
            result.setIngredients("米粉、螺蛳汤、酸笋、腐竹、花生、木耳");
            result.setCustom("很多本地人把吃螺蛳粉当作日常社交和夜生活的一部分，具有浓郁市井气。");
            result.setProcessText("先熬制螺蛳汤底，再加入米粉和配菜煮制，最后调出酸辣鲜香的层次。");
            similarityFoods.add("桂林米粉");
            similarityFoods.add("老友粉");
            similarityFoods.add("酸笋米粉");
        }
        result.setSimilarityFoods(similarityFoods);
        return result;
    }
}
