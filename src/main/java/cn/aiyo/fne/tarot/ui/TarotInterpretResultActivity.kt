package cn.aiyo.fne.tarot.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ScrollView
import cn.aiyo.fne.tarot.bean.CardBean
import cn.aiyo.fne.tarot.databinding.TarotInterpretResultBinding
import cn.aiyo.fne.tarot.net.HttpService
import cn.aiyo.fne.tarot.utils.ImageLoaderUtil
import cn.aiyo.fne.tarot.utils.SizeUtils
import cn.aiyo.fne.tarot.utils.ToastUtils
import cn.aiyo.fne.tarot.utils.setOnSingleClickListener
import io.noties.markwon.Markwon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

class TarotInterpretResultActivity: TarotBaseBindingActivity<TarotInterpretResultBinding>() {

    companion object{
        private const val KEY_ARG_EXPLAIN_BEAN = "KEY_ARG_EXPLAIN_BEAN"
        fun createIntent(context: Context, cardBean: CardBean): Intent {
            return Intent(context, TarotInterpretResultActivity::class.java).also {
                val argBundle = Bundle().also { args ->
                    args.putSerializable(KEY_ARG_EXPLAIN_BEAN, cardBean)
                }
                it.putExtras(argBundle)
            }
        }
    }

    private val mCardBean by lazy {
        intent.getSerializableExtra(KEY_ARG_EXPLAIN_BEAN) as? CardBean
    }

    private val mMarkDown by lazy {
        Markwon.create(this)
    }

    override fun targetBinding(): TarotInterpretResultBinding {
        return TarotInterpretResultBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding.back.setOnSingleClickListener {
            finish()
        }
        mBinding.tarot.setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }
        notifyPageWidget()
        startTarotExplainOpera()

//        var interpret = "# Common 规范说明\n" +
//                "本规范旨在统一文档、代码或项目协作中的通用标准，确保内容一致性、可读性和可维护性，适用于各类技术文档、团队协作文件等场景。\n" +
//                "\n" +
//                "---\n" +
//                "\n" +
//                "## 1. 基础格式规范\n" +
//                "- 编码格式：统一使用 UTF-8 编码，避免中文乱码问题。\n" +
//                "- 换行规则：采用 Unix 风格换行符（LF），不使用 Windows 风格（CRLF）。\n" +
//                "- 缩进标准：使用 2 个空格作为缩进，禁止混合使用空格和制表符（Tab）。\n" +
//                "- 文件名命名：采用小写字母 + 连字符（kebab-case），例如 `user-profile.md`，禁止中文、大写字母或特殊字符。\n" +
//                "\n" +
//                "---\n" +
//                "\n" +
//                "## 2. Markdown 语法规范\n" +
//                "### 2.1 标题层级\n" +
//                "- 一级标题（#）仅用于文档主标题，全篇最多 1 个。\n" +
//                "- 层级依次递减（## → ### → ####），最多支持 4 级标题，避免层级混乱。\n" +
//                "- 标题末尾不加标点，标题与内容之间空 1 行。\n" +
//                "\n" +
//                "### 2.2 文本格式\n" +
//                "- 强调：重要信息用加粗（**内容**），次要强调用斜体（*内容*），避免过度使用。\n" +
//                "- 列表：\n" +
//                "  - 无序列表使用短横线（-）+ 空格开头，而非星号（*）或加号（+）。\n" +
//                "  - 有序列表使用阿拉伯数字（1. 2. 3.）+ 空格开头，编号连续不中断。\n" +
//                "  - 列表嵌套时，子列表缩进 2 个空格，与父列表对齐。\n" +
//                "- 链接：优先使用相对路径，格式为 `[显示文本](链接地址 \"可选描述\")`，例如 `[示例文档](docs/example.md)`。\n" +
//                "- 图片：格式为 `![图片描述](图片路径)`，描述需简洁准确，便于无障碍阅读。\n" +
//                "\n" +
//                "### 2.3 代码块\n" +
//                "- 行内代码用反引号（`code`）包裹，适用于单个函数名、变量名等。\n" +
//                "- 多行代码块用三个反引号（```）包裹，必须指定语言类型，例如 ```python、```json。\n" +
//                "- 代码块末尾需另起一行，反引号单独成行，示例：\n" +
//                "```python\n" +
//                "def hello():\n" +
//                "    print(\"Hello, Common!\")\n" +
//                "```\n" +
//                "\n" +
//                "---\n" +
//                "\n" +
//                "## 3. 内容组织规范\n" +
//                "- 文档结构：遵循“总-分”逻辑，先概述核心内容，再分模块详细说明。\n" +
//                "- 段落间距：段落之间空 1 行，段落内不换行，由编辑器自动排版。\n" +
//                "- 表格：\n" +
//                "  - 表头与内容对齐，使用短横线（-）分隔表头和表体，两侧保留竖线（|）。\n" +
//                "  - 表格内容过长时可换行，换行符用 `<br>`，示例：\n" +
//                "\n" +
//                "| 字段名   | 说明                  | 类型  |\n" +
//                "|----------|-----------------------|-------|\n" +
//                "| username | 用户名称（唯一标识）<br>长度 3-20 位 | 字符串|\n" +
//                "\n" +
//                "- 注释：Markdown 无原生注释语法，如需临时注释，使用 `<!-- 注释内容 -->`，发布前删除无关注释。\n" +
//                "\n" +
//                "---\n" +
//                "\n" +
//                "## 4. 通用协作规范\n" +
//                "- 内容准确性：确保信息真实有效，引用外部资源需标注来源。\n" +
//                "- 语言风格：使用简洁、客观的书面语，避免口语化、情绪化表达，中文文档以中文为主，专业术语可保留英文并补充说明。\n" +
//                "- 版本控制：修改文档时，需在提交记录中说明修改内容，便于追溯。\n" +
//                "\n" +
//                "---\n" +
//                "\n" +
//                "要不要我帮你生成一份**适配代码仓库的 Common 规范扩展版**，包含代码注释、提交信息等专项规则？"
//        mMarkDown.setMarkdown(mBinding.interpret, interpret.replace("\n", "  \n").orEmpty())
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mBinding.scrollV.setOnScrollChangeListener { v, scrollX, scrollY, oldScrollX, oldScrollY ->
                if(scrollY < oldScrollY) {
                    autoScrollBottomState.set(false)
                }
            }
        }
    }

    private fun notifyPageWidget() {
        mBinding.questionTv.text = mCardBean?.questionStr
        val coverIvs = arrayOf(mBinding.image1, mBinding.image2, mBinding.image3)
        val nameTvs = arrayOf(mBinding.image1Name, mBinding.image2Name, mBinding.image3Name)
        val locationTvs =
            arrayOf(mBinding.image1Plaques, mBinding.image2Plaques, mBinding.image3Plaques)
        val cardInfoBeanLst = mCardBean?.lists.orEmpty()
        for (index in cardInfoBeanLst.indices) {
            val cardInfoBean = cardInfoBeanLst[index]
            ImageLoaderUtil.loadCornerPathImage(
                cardInfoBean.image.orEmpty(),
                coverIvs[index],
                SizeUtils.dp2px(8f)
            )
            nameTvs[index].text = cardInfoBean.name
            locationTvs[index].text = cardInfoBean.plaquesText
        }
    }

    private val autoScrollBottomState = AtomicBoolean(true)
    private fun startTarotExplainOpera() {
        launchStart({
            val paramMap = mutableMapOf("id" to mCardBean?.id.orEmpty())
            HttpService.loadTarotExplanation(paramMap).collect{
                withContext(Dispatchers.Main) {
                    mMarkDown.setMarkdown(mBinding.interpret, it.answer.replace("\n", "  \n"))
                    if(autoScrollBottomState.get()) {
                        mBinding.scrollV.fullScroll(ScrollView.FOCUS_DOWN)
                    }
                }
            }
        }, {
        }, {
            it.printStackTrace()
            ToastUtils.showShort(this,"解读异常～")
        }, {
        })
    }
}