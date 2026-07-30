package ru.progyammer.mdown.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import ru.progyammer.mdown.databinding.FragmentEditorBinding

class EditorFragment : Fragment() {
    companion object {
        fun newInstance() = EditorFragment()
    }

    private lateinit var binding: FragmentEditorBinding
    private val viewModel: TextViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentEditorBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.editText.apply {
            addTextChangedListener { text ->
                viewModel.setText(text.toString())
            }
            setText(viewModel.text.value!!)
            post { scrollTo(0, viewModel.scrollY.value!!) }

            setOnScrollChangeListener { _, _, scrollY, _, _ ->
                viewModel.setScrollY(scrollY)
            }
        }
    }
}
