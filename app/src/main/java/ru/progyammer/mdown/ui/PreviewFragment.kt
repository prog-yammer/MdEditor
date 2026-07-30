package ru.progyammer.mdown.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.AbsoluteSizeSpan
import android.text.style.BulletSpan
import android.text.style.ImageSpan
import android.text.style.LeadingMarginSpan.*
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.URLSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import ru.progyammer.mdown.databinding.FragmentPreviewBinding
import ru.progyammer.mdown.parser.model.BlockType
import ru.progyammer.mdown.parser.MarkdownParser
import ru.progyammer.mdown.parser.model.InlineType

class PreviewFragment : Fragment() {

    companion object {
        fun newInstance() = PreviewFragment()
    }

    private lateinit var binding: FragmentPreviewBinding
    private val viewModel: TextViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPreviewBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.scrollView.apply {
            setOnScrollChangeListener { _, _, scrollY, _, _ ->
                viewModel.setScrollY(scrollY)
            }

            post { scrollTo(0, viewModel.scrollY.value!!) }
        }

        binding.textView.apply {

            post { text = parseMarkdown(viewModel.text.value!!) }
            movementMethod = LinkMovementMethod.getInstance()
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun parseMarkdown(md: String): SpannableStringBuilder {
        val ssb = SpannableStringBuilder()
        var offset = 0

        val parser = MarkdownParser()
        val blocks = parser.parse(md)

        val delimiter = "\n\n"

        for (block in blocks) {
            var text = block.text

            ssb.append(text)
            ssb.append(delimiter)

            val end = offset + text.length

            when (block.type) {
                BlockType.Header1 -> ssb.setSpan(AbsoluteSizeSpan(28, true), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                BlockType.Header2 -> ssb.setSpan(AbsoluteSizeSpan(24, true), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                BlockType.Header3 -> ssb.setSpan(AbsoluteSizeSpan(20, true), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                BlockType.BulletList1 -> ssb.setSpan(BulletSpan(15, Color.BLUE, 10), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                BlockType.BulletList2 -> {
                    ssb.setSpan(Standard(50, 50), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(BulletSpan(15, Color.RED, 10), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                BlockType.NumericList1 -> ssb.setSpan(Standard(0, 50), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                BlockType.NumericList2 -> ssb.setSpan(Standard(50, 100), offset, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                BlockType.Text -> {}
            }

            block.inlines.forEach {
                val start = it.range.first + offset
                val end = it.range.last + offset
                when(it.type) {
                    InlineType.Bold -> ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    InlineType.Italic -> ssb.setSpan(StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    InlineType.LineThrough -> ssb.setSpan(StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    InlineType.Link -> ssb.setSpan(URLSpan(it.data), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    InlineType.Photo -> {
                        Glide.with(requireContext())
                            .asDrawable()
                            .load(it.data)
                            .into(object : CustomTarget<Drawable>() {
                                override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                                    val maxWidth = binding.textView.run { width - paddingLeft - paddingRight }

                                    val originalWidth = resource.intrinsicWidth
                                    val originalHeight = resource.intrinsicHeight
                                    val scale = if (originalWidth > maxWidth)
                                        maxWidth.toFloat() / originalWidth
                                    else
                                        1f

                                    val targetWidth = (originalWidth * scale).toInt()
                                    val targetHeight = (originalHeight * scale).toInt()

                                    resource.setBounds(0, 0, targetWidth, targetHeight)
                                    ssb.setSpan(
                                        ImageSpan(resource, ImageSpan.ALIGN_BASELINE),
                                        start,
                                        end,
                                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                    binding.textView.text = ssb
                                }
                                override fun onLoadCleared(placeholder: Drawable?) {}
                            })
                    }
                }
            }

            offset = end + delimiter.length
        }

        return ssb
    }
}