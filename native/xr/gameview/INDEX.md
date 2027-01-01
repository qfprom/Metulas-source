# Part 4: 00152b3c to the end, libmetulas_xr.so, and the embedded DEX

Addresses are Ghidra addresses (file address + 0x100000).

## Result

- **The author's own native code ends at 0014e8ec**, inside part 3. The last author function is `_INIT_2` (0014e76c). Everything from 0014e8ec to the PLT (0016fad0) is library code.
- So all 181 functions that Ghidra lists from 00152b3c on are library code. There is nothing to convert, and this folder has no C++ file and no `types.h`.
- The one piece of author code in this part is the DEX: `GameView.java`.

## How this was checked

The `.comment` section names clang 18.0.3 (build 12470979, r522817c). The static libraries of NDK 27.2.12479018 were compared with the binary: `libc++_static.a`, `libc++abi.a`, `libunwind.a` and the builtins archive.
Every function of these archives was searched in `.text`, with the words that the linker changes (relocations) left out.

- Every Ghidra function from 0014e8ec to 0016fa30 is identical to a function of these archives, except for the words that the linker changes. The next one, 0016fad0, is the PLT header, which the linker makes.
- No function of 8 or more compared words before 0014e8ec matches, so no library object lies between the author's functions. Templates that the author's own files instantiate are there, as usual.
- Between the library functions only 8 byte pieces are left over, for example 00155d0c: `bti c` and a jump to a function with the same content, such as `operator delete`. At 0016b994 there are 12 filler bytes. No other code is hidden between 0014e8ec and 0016fad0.
- Most names come from the symbols of the archives. Some functions have the same code as others in the archives. Six names (00166b78, 00166c20, 00166cc8, 00169fa8, 00169fb4, 0016a3ec) were chosen by their place and content.

## GameView.java

`com.stormwiwormpi.metulas.vr.GameView` with the inner class `Pad` and four anonymous classes. The DEX lies at file offset 0x1aaf8 and is 0x75c0 bytes long. The library loads it with `InMemoryDexClassLoader` (part 1).

State: done. The file was compiled with javac 17 and d8 and compared with the original smali, method by method:

- All methods with own code, the lambda bodies included, give the same instructions as the original. The only difference is in `key()`: two registers are swapped.
- The remaining differences are names and access methods that d8 makes for lambdas.
- The order of the methods follows the original line numbers. Names of parameters and local variables are not in the DEX and were chosen.

Behaviour worth knowing:

- `home()`: without a picture from the game the first press only waits. `onPicture` then runs it again. A second press goes to Metulas at once.
- `attach()`: after a failed `addView` there is no further attempt, and `pad` stays set although it is not on screen.
- `screen()` passes a portrait size on without swapping it. `surfaceChanged` ignores portrait sizes, but still hands over the surface.
- `buzz()` ignores the hand. Strength 1.0 gives 160 of 255, and the time is limited to 8 to 400 ms.
- In viewer mode a touch beside the buttons is the right trigger. HOME and VIEWER show only for 3 s after a touch.
- `Pad.handDrag` and `Pad.downAt` are never read.
- Keys and sticks reach the library through a proxy in front of the window callback of the game's activity. The game does not see events that the proxy uses.

## Functions of the range

Shortened: `AbstractManglingParser` stands for `AbstractManglingParser<ManglingParser<DefaultAllocator>, DefaultAllocator>`; the namespaces `(anonymous namespace)`, `itanium_demangle`, `libunwind` and `__ndk1` are left out.

| Address | Name in the library | Source file | State |
|---|---|---|---|
| 00152b3c | `AbstractManglingParser::parseType()` | cxa_demangle.cpp | library |
| 00153ec0 | `AbstractManglingParser::SaveTemplateParams::SaveTemplateParams(AbstractManglingParser*)` | cxa_demangle.cpp | library |
| 00154074 | `AbstractManglingParser::parseName(AbstractManglingParser::NameState*)` | cxa_demangle.cpp | library |
| 001547b8 | `AbstractManglingParser::parseTemplateArg()` | cxa_demangle.cpp | library |
| 00154b2c | `PODSmallVector<Node*, 32ul>::push_back(Node* const&)` | cxa_demangle.cpp | library |
| 00154c04 | `Node* AbstractManglingParser::make<EnableIfAttr, NodeArray>(NodeArray&&)` | cxa_demangle.cpp | library |
| 00154ca4 | `AbstractManglingParser::popTrailingNodeArray(unsigned long)` | cxa_demangle.cpp | library |
| 00154e00 | `Node* AbstractManglingParser::make<FunctionEncoding, Node*&, Node*&, NodeArray&, Node*&, Node*&, Qualifiers&, FunctionRefQual&>(Node*&, Node*&, NodeArray&, Node*&, Node*&, Qualifiers&, FunctionRefQual&)` | cxa_demangle.cpp | library |
| 00154ef4 | `AbstractManglingParser::SaveTemplateParams::~SaveTemplateParams()` | cxa_demangle.cpp | library |
| 001550d8 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [31], Node*&>(char const (&) [31], Node*&)` | cxa_demangle.cpp | library |
| 00155188 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [12], Node*&>(char const (&) [12], Node*&)` | cxa_demangle.cpp | library |
| 00155238 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [9], Node*&>(char const (&) [9], Node*&)` | cxa_demangle.cpp | library |
| 001552e8 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [14], Node*&>(char const (&) [14], Node*&)` | cxa_demangle.cpp | library |
| 00155398 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [19], Node*&>(char const (&) [19], Node*&)` | cxa_demangle.cpp | library |
| 00155448 | `AbstractManglingParser::parseCallOffset()` | cxa_demangle.cpp | library |
| 001555f8 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [27], Node*&>(char const (&) [27], Node*&)` | cxa_demangle.cpp | library |
| 001556a8 | `Node* AbstractManglingParser::make<CtorVtableSpecialName, Node*&, Node*&>(Node*&, Node*&)` | cxa_demangle.cpp | library |
| 00155750 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [41], Node*&>(char const (&) [41], Node*&)` | cxa_demangle.cpp | library |
| 00155800 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [18], Node*&>(char const (&) [18], Node*&)` | cxa_demangle.cpp | library |
| 001558b0 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [22], Node*&>(char const (&) [22], Node*&)` | cxa_demangle.cpp | library |
| 0015595c | `Node* AbstractManglingParser::make<SpecialName, char const (&) [25], Node*&>(char const (&) [25], Node*&)` | cxa_demangle.cpp | library |
| 00155a0c | `AbstractManglingParser::parseModuleNameOpt(ModuleName*&)` | cxa_demangle.cpp | library |
| 00155e94 | `AbstractManglingParser::parseSourceName(AbstractManglingParser::NameState*)` | cxa_demangle.cpp | library |
| 00156050 | `Node* AbstractManglingParser::make<NameType, std::basic_string_view<char, std::char_traits<char>>&>(std::basic_string_view<char, std::char_traits<char>>&)` | cxa_demangle.cpp | library |
| 001560f0 | `NameType::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 001562c8 | `AbstractManglingParser::parseUnscopedName(AbstractManglingParser::NameState*, bool*)` | cxa_demangle.cpp | library |
| 00156448 | `AbstractManglingParser::parseTemplateArgs(bool)` | cxa_demangle.cpp | library |
| 001569e4 | `Node* AbstractManglingParser::make<NameWithTemplateArgs, Node*&, Node*&>(Node*&, Node*&)` | cxa_demangle.cpp | library |
| 00156a8c | `AbstractManglingParser::parseTemplateParam()` | cxa_demangle.cpp | library |
| 00156e5c | `AbstractManglingParser::parseDecltype()` | cxa_demangle.cpp | library |
| 00156fa0 | `AbstractManglingParser::parseSubstitution()` | cxa_demangle.cpp | library |
| 0015727c | `AbstractManglingParser::parseUnqualifiedName(AbstractManglingParser::NameState*, Node*, ModuleName*)` | cxa_demangle.cpp | library |
| 0015785c | `Node* AbstractManglingParser::make<NameType, std::basic_string_view<char, std::char_traits<char>>>(std::basic_string_view<char, std::char_traits<char>>&&)` | cxa_demangle.cpp | library |
| 001578fc | `PODSmallVector<PODSmallVector<Node*, 8ul>*, 4ul>::push_back(PODSmallVector<Node*, 8ul>* const&)` | cxa_demangle.cpp | library |
| 001579d4 | `Node* AbstractManglingParser::make<NameType, char const (&) [5]>(char const (&) [5])` | cxa_demangle.cpp | library |
| 00157a7c | `ForwardTemplateReference::hasRHSComponentSlow(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00157d88 | `AbstractManglingParser::parseExpr()` | cxa_demangle.cpp | library |
| 00159198 | `Node* AbstractManglingParser::make<PostfixExpr, Node*&, std::basic_string_view<char, std::char_traits<char>>&, Node::Prec>(Node*&, std::basic_string_view<char, std::char_traits<char>>&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 00159258 | `Node* AbstractManglingParser::make<ArraySubscriptExpr, Node*&, Node*&, Node::Prec>(Node*&, Node*&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 00159314 | `Node* AbstractManglingParser::make<MemberExpr, Node*&, std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node::Prec>(Node*&, std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 001593e0 | `Node* AbstractManglingParser::make<NewExpr, NodeArray&, Node*&, NodeArray&, bool&, bool, Node::Prec>(NodeArray&, Node*&, NodeArray&, bool&, bool&&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 001594d4 | `Node* AbstractManglingParser::make<CallExpr, Node*&, NodeArray, Node::Prec>(Node*&, NodeArray&&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 00159594 | `Node* AbstractManglingParser::make<ConversionExpr, Node*&, NodeArray&, Node::Prec>(Node*&, NodeArray&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 00159654 | `Node* AbstractManglingParser::make<ConditionalExpr, Node*&, Node*&, Node*&, Node::Prec>(Node*&, Node*&, Node*&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 0015971c | `Node* AbstractManglingParser::make<CastExpr, std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node*&, Node::Prec>(std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node*&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 001597e4 | `AbstractManglingParser::parseExprPrimary()` | cxa_demangle.cpp | library |
| 0015a6cc | `AbstractManglingParser::parseFunctionParam()` | cxa_demangle.cpp | library |
| 0015aa88 | `AbstractManglingParser::parseBracedExpr()` | cxa_demangle.cpp | library |
| 0015ad1c | `Node* AbstractManglingParser::make<InitListExpr, std::nullptr_t, NodeArray>(std::nullptr_t&&, NodeArray&&)` | cxa_demangle.cpp | library |
| 0015adc0 | `AbstractManglingParser::parsePointerToMemberConversionExpr(Node::Prec)` | cxa_demangle.cpp | library |
| 0015af3c | `Node* AbstractManglingParser::make<EnclosingExpr, char const (&) [10], Node*&, Node::Prec>(char const (&) [10], Node*&, Node::Prec&&)` | cxa_demangle.cpp | library |
| 0015affc | `AbstractManglingParser::parseRequiresExpr()` | cxa_demangle.cpp | library |
| 0015b504 | `AbstractManglingParser::parseSubobjectExpr()` | cxa_demangle.cpp | library |
| 0015b874 | `Node* AbstractManglingParser::make<ParameterPackExpansion, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 0015b914 | `Node* AbstractManglingParser::make<SizeofParamPackExpr, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 0015b9b4 | `Node* AbstractManglingParser::make<EnclosingExpr, char const (&) [11], Node*&>(char const (&) [11], Node*&)` | cxa_demangle.cpp | library |
| 0015ba68 | `Node* AbstractManglingParser::make<NodeArrayNode, NodeArray>(NodeArray&&)` | cxa_demangle.cpp | library |
| 0015bb04 | `Node* AbstractManglingParser::make<InitListExpr, Node*&, NodeArray>(Node*&, NodeArray&&)` | cxa_demangle.cpp | library |
| 0015bbb0 | `Node* AbstractManglingParser::make<NameType, char const (&) [6]>(char const (&) [6])` | cxa_demangle.cpp | library |
| 0015bc58 | `Node* AbstractManglingParser::make<ThrowExpr, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 0015bcf8 | `AbstractManglingParser::parseUnresolvedName(bool)` | cxa_demangle.cpp | library |
| 0015c2a4 | `Node* AbstractManglingParser::make<BinaryExpr, Node*&, std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node::Prec&>(Node*&, std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node::Prec&)` | cxa_demangle.cpp | library |
| 0015c370 | `BinaryExpr::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 0015c648 | `Node::printAsOperand(OutputBuffer&, Node::Prec, bool) const` | cxa_demangle.cpp | library |
| 0015c7b4 | `Node* AbstractManglingParser::make<PrefixExpr, std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node::Prec&>(std::basic_string_view<char, std::char_traits<char>>&, Node*&, Node::Prec&)` | cxa_demangle.cpp | library |
| 0015c874 | `PrefixExpr::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 0015dc38 | `AbstractManglingParser::parseIntegerLiteral(std::basic_string_view<char, std::char_traits<char>>)` | cxa_demangle.cpp | library |
| 0015dd84 | `Node* AbstractManglingParser::make<BoolExpr, int>(int&&)` | cxa_demangle.cpp | library |
| 0015de28 | `Node* AbstractManglingParser::make<StringLiteral, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 0015dec8 | `Node* AbstractManglingParser::make<NameType, char const (&) [8]>(char const (&) [8])` | cxa_demangle.cpp | library |
| 0015df70 | `AbstractManglingParser::parseUnnamedTypeName(AbstractManglingParser::NameState*)` | cxa_demangle.cpp | library |
| 0015e6cc | `Node* AbstractManglingParser::make<LambdaExpr, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 0015e76c | `Node* AbstractManglingParser::make<EnumLiteral, Node*&, std::basic_string_view<char, std::char_traits<char>>&>(Node*&, std::basic_string_view<char, std::char_traits<char>>&)` | cxa_demangle.cpp | library |
| 0015e818 | `IntegerLiteral::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 0015f360 | `AbstractManglingParser::ScopedTemplateParamList::ScopedTemplateParamList(AbstractManglingParser*)` | cxa_demangle.cpp | library |
| 0015f488 | `AbstractManglingParser::parseTemplateParamDecl(PODSmallVector<Node*, 8ul>*)` | cxa_demangle.cpp | library |
| 0015f988 | `Node* AbstractManglingParser::make<ClosureTypeName, NodeArray&, Node*&, NodeArray&, Node*&, std::basic_string_view<char, std::char_traits<char>>&>(NodeArray&, Node*&, NodeArray&, Node*&, std::basic_string_view<char, std::char_traits<char>>&)` | cxa_demangle.cpp | library |
| 0015fa68 | `AbstractManglingParser::ScopedTemplateParamList::~ScopedTemplateParamList()` | cxa_demangle.cpp | library |
| 0015fae4 | `UnnamedTypeName::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 0015fc34 | `AbstractManglingParser::parseTemplateParamDecl(PODSmallVector<Node*, 8ul>*)::'lambda'(TemplateParamKind)::operator()(TemplateParamKind) const` | cxa_demangle.cpp | library |
| 0015fd84 | `Node* AbstractManglingParser::make<TemplateParamPackDecl, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 001608d4 | `ClosureTypeName::printDeclarator(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00161104 | `Node* AbstractManglingParser::make<FunctionParam, std::basic_string_view<char, std::char_traits<char>>&>(std::basic_string_view<char, std::char_traits<char>>&)` | cxa_demangle.cpp | library |
| 001611a4 | `FunctionParam::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00161680 | `FoldExpr::printLeft(OutputBuffer&) const::'lambda'()::operator()() const` | cxa_demangle.cpp | library |
| 001617a0 | `ParameterPackExpansion::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 001631f0 | `AbstractManglingParser::parseUnresolvedType()` | cxa_demangle.cpp | library |
| 00163374 | `AbstractManglingParser::parseSimpleId()` | cxa_demangle.cpp | library |
| 0016344c | `AbstractManglingParser::parseBaseUnresolvedName()` | cxa_demangle.cpp | library |
| 00163680 | `QualifiedName::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 001637a0 | `AbstractManglingParser::parseOperatorName(AbstractManglingParser::NameState*)` | cxa_demangle.cpp | library |
| 00163ea4 | `AbstractManglingParser::parseAbiTags(Node*)` | cxa_demangle.cpp | library |
| 00164024 | `SpecialSubstitution::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00164884 | `Node* AbstractManglingParser::make<CtorDtorName, Node*&, bool, int&>(Node*&, bool&&, int&)` | cxa_demangle.cpp | library |
| 00164944 | `CtorDtorName::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00164dc0 | `parse_discriminator(char const*, char const*)` | cxa_demangle.cpp | library |
| 00164e70 | `Node* AbstractManglingParser::make<NameType, char const (&) [15]>(char const (&) [15])` | cxa_demangle.cpp | library |
| 00164f18 | `Node* AbstractManglingParser::make<LocalName, Node*&, Node*&>(Node*&, Node*&)` | cxa_demangle.cpp | library |
| 00164fc0 | `LocalName::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 0016612c | `AbstractManglingParser::parseFunctionType()` | cxa_demangle.cpp | library |
| 0016671c | `AbstractManglingParser::parseQualifiedType()` | cxa_demangle.cpp | library |
| 00166b78 | `Node* AbstractManglingParser::make<NameType, char const (&) [10]>(char const (&) [10])` | cxa_demangle.cpp | library |
| 00166c20 | `Node* AbstractManglingParser::make<NameType, char const (&) [9]>(char const (&) [9])` | cxa_demangle.cpp | library |
| 00166cc8 | `Node* AbstractManglingParser::make<NameType, char const (&) [11]>(char const (&) [11])` | cxa_demangle.cpp | library |
| 00166d70 | `Node* AbstractManglingParser::make<TransformedType, std::basic_string_view<char, std::char_traits<char>>&, Node*&>(std::basic_string_view<char, std::char_traits<char>>&, Node*&)` | cxa_demangle.cpp | library |
| 00166e1c | `Node* AbstractManglingParser::make<BinaryFPType, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 00166ebc | `Node* AbstractManglingParser::make<BitIntType, Node*&, bool&>(Node*&, bool&)` | cxa_demangle.cpp | library |
| 00166f6c | `Node* AbstractManglingParser::make<PostfixQualifiedType, Node*&, std::basic_string_view<char, std::char_traits<char>>&>(Node*&, std::basic_string_view<char, std::char_traits<char>>&)` | cxa_demangle.cpp | library |
| 00167018 | `AbstractManglingParser::parseVectorType()` | cxa_demangle.cpp | library |
| 00167328 | `AbstractManglingParser::parseClassEnumType()` | cxa_demangle.cpp | library |
| 001674bc | `Node* AbstractManglingParser::make<PointerType, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 00167568 | `Node* AbstractManglingParser::make<ReferenceType, Node*&, ReferenceKind>(Node*&, ReferenceKind&&)` | cxa_demangle.cpp | library |
| 00167624 | `Node* AbstractManglingParser::make<PostfixQualifiedType, Node*&, char const (&) [9]>(Node*&, char const (&) [9])` | cxa_demangle.cpp | library |
| 001676d4 | `Node* AbstractManglingParser::make<PostfixQualifiedType, Node*&, char const (&) [11]>(Node*&, char const (&) [11])` | cxa_demangle.cpp | library |
| 00167784 | `NoexceptSpec::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 001689f8 | `Node* AbstractManglingParser::make<PixelVectorType, Node*&>(Node*&)` | cxa_demangle.cpp | library |
| 00168a98 | `Node* AbstractManglingParser::make<VectorType, Node*&, Node*&>(Node*&, Node*&)` | cxa_demangle.cpp | library |
| 00168b40 | `PixelVectorType::printLeft(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00168dc4 | `Node* AbstractManglingParser::make<ArrayType, Node*&, Node*&>(Node*&, Node*&)` | cxa_demangle.cpp | library |
| 00169040 | `Node* AbstractManglingParser::make<PointerToMemberType, Node*&, Node*&>(Node*&, Node*&)` | cxa_demangle.cpp | library |
| 00169d84 | `ReferenceType::collapse(OutputBuffer&) const` | cxa_demangle.cpp | library |
| 00169f30 | `operator new(unsigned long)` | stdlib_new_delete.cpp | library |
| 00169fa8 | `__cxxabiv1::__getExceptionClass(_Unwind_Exception const*)` | cxa_exception.cpp | library |
| 00169fb4 | `__cxxabiv1::__isOurExceptionClass(_Unwind_Exception const*)` | cxa_exception.cpp | library |
| 00169fd8 | `__cxa_allocate_exception` | cxa_exception.cpp | library |
| 0016a028 | `__cxa_begin_catch` | cxa_exception.cpp | library |
| 0016a0d4 | `__cxa_free_exception` | cxa_exception.cpp | library |
| 0016a0f8 | `__cxa_throw` | cxa_exception.cpp | library |
| 0016a1e4 | `__cxxabiv1::failed_throw(__cxxabiv1::__cxa_exception*)` | cxa_exception.cpp | library |
| 0016a208 | `__cxxabiv1::__aligned_malloc_with_fallback(unsigned long)` | fallback_malloc.cpp | library |
| 0016a264 | `fallback_malloc(unsigned long)` | fallback_malloc.cpp | library |
| 0016a3ec | `__cxxabiv1::__free_with_fallback(void*)` | fallback_malloc.cpp | library |
| 0016a750 | `__cxxabiv1::scan_eh_tab(__cxxabiv1::scan_results&, _Unwind_Action, bool, _Unwind_Exception*, _Unwind_Context*)` | cxa_personality.cpp | library |
| 0016acdc | `__cxxabiv1::readEncodedPointer(unsigned char const**, unsigned char, unsigned long)` | cxa_personality.cpp | library |
| 0016aec8 | `__cxxabiv1::exception_spec_can_catch(long, unsigned char const*, unsigned char, __cxxabiv1::__shim_type_info const*, void*, _Unwind_Exception*, unsigned long)` | cxa_personality.cpp | library |
| 0016afe8 | `__emutls_get_address` | emutls.c | library |
| 0016b1d4 | `__emutls_unregister_key` | emutls.c | library |
| 0016b210 | `emutls_init` | emutls.c | library |
| 0016b24c | `emutls_key_destructor` | emutls.c | library |
| 0016b2d4 | `init_have_lse_atomics` | aarch64.c | library |
| 0016b36c | `__init_cpu_features_constructor` | aarch64.c | library |
| 0016b908 | `__init_cpu_features` | aarch64.c | library |
| 0016b9a0 | `__aarch64_ldadd4_acq_rel` | outline_atomic_ldadd4_4.S | library |
| 0016b9d0 | `__aarch64_ldadd8_relax` | outline_atomic_ldadd8_1.S | library |
| 0016ba00 | `__aarch64_ldadd8_acq_rel` | outline_atomic_ldadd8_4.S | library |
| 0016ba30 | `_Unwind_RaiseException` | UnwindLevel1.c | library |
| 0016bb28 | `unwind_phase2` | UnwindLevel1.c | library |
| 0016bc5c | `_Unwind_Resume` | UnwindLevel1.c | library |
| 0016bce0 | `unwind_phase2_forced` | UnwindLevel1.c | library |
| 0016bdd4 | `_Unwind_GetLanguageSpecificData` | UnwindLevel1.c | library |
| 0016be08 | `_Unwind_GetRegionStart` | UnwindLevel1.c | library |
| 0016be44 | `_Unwind_GetIP` | UnwindLevel1.c | library |
| 0016be74 | `_Unwind_SetIP` | UnwindLevel1.c | library |
| 0016be84 | `__unw_init_local` | libunwind.cpp | library |
| 0016bf2c | `__unw_get_reg` | libunwind.cpp | library |
| 0016bfa8 | `__unw_set_reg` | libunwind.cpp | library |
| 0016c094 | `__unw_step` | libunwind.cpp | library |
| 0016c0a8 | `__unw_step_stage2` | libunwind.cpp | library |
| 0016c0bc | `__unw_get_proc_info` | libunwind.cpp | library |
| 0016c0fc | `__unw_resume` | libunwind.cpp | library |
| 0016c124 | `CFI_Parser::decodeFDE(LocalAddressSpace&, unsigned long, CFI_Parser::FDE_Info*, CFI_Parser::CIE_Info*, bool)` | libunwind.cpp | library |
| 0016c2b4 | `CFI_Parser::parseCIE(LocalAddressSpace&, unsigned long, CFI_Parser::CIE_Info*)` | libunwind.cpp | library |
| 0016c94c | `UnwindCursor<...>::setInfoBasedOnIPRegister(bool)` | libunwind.cpp | library |
| 0016cbcc | `UnwindCursor<...>::getRegisterName(int)` | libunwind.cpp | library |
| 0016cbd8 | `UnwindCursor<...>::stepThroughSigReturn(Registers_arm64&)` | libunwind.cpp | library |
| 0016ccf8 | `DwarfInstructions<...>::stepWithDwarf(LocalAddressSpace&, unsigned long, unsigned long, Registers_arm64&, bool&, bool)` | libunwind.cpp | library |
| 0016d180 | `CFI_Parser::parseFDEInstructions(LocalAddressSpace&, CFI_Parser::FDE_Info const&, CFI_Parser::CIE_Info const&, unsigned long, int, CFI_Parser::PrologInfo*)` | libunwind.cpp | library |
| 0016ddc8 | `DwarfInstructions<...>::getCFA(LocalAddressSpace&, CFI_Parser::PrologInfo const&, Registers_arm64 const&)` | libunwind.cpp | library |
| 0016defc | `DwarfInstructions<...>::getSavedRegister(LocalAddressSpace&, Registers_arm64 const&, unsigned long, CFI_Parser::RegisterLocation const&)` | libunwind.cpp | library |
| 0016e10c | `LocalAddressSpace::getEncodedP(unsigned long&, unsigned long, unsigned char, unsigned long)` | libunwind.cpp | library |
| 0016e498 | `LocalAddressSpace::getULEB128(unsigned long&, unsigned long)` | libunwind.cpp | library |
| 0016e660 | `DwarfInstructions<...>::evaluateExpression(unsigned long, LocalAddressSpace&, Registers_arm64 const&, unsigned long)` | libunwind.cpp | library |
| 0016f01c | `UnwindCursor<...>::getInfoFromDwarfSection(unsigned long, UnwindInfoSections const&, unsigned int)` | libunwind.cpp | library |
| 0016f424 | `EHHeaderParser::decodeEHHdr(LocalAddressSpace&, unsigned long, unsigned long, EHHeaderParser::EHHeaderInfo&)` | libunwind.cpp | library |
| 0016f544 | `CFI_Parser::findFDE(LocalAddressSpace&, unsigned long, unsigned long, unsigned long, unsigned long, CFI_Parser::FDE_Info*, CFI_Parser::CIE_Info*)` | libunwind.cpp | library |
| 0016f70c | `EHHeaderParser::findFDE(LocalAddressSpace&, unsigned long, unsigned long, unsigned int, CFI_Parser::FDE_Info*, CFI_Parser::CIE_Info*)` | libunwind.cpp | library |
| 0016f874 | `EHHeaderParser::getTableEntrySize(unsigned char)` | libunwind.cpp | library |
| 0016f970 | `Registers_arm64::getRegisterName(int)` | libunwind.cpp | library |
| 0016f9a0 | `__libunwind_Registers_arm64_jumpto` | UnwindRegistersRestore.S | library |
| 0016fa30 | `__unw_getcontext` | UnwindRegistersSave.S | library |
| 0016fad0 | PLT header | made by the linker | library |

The same object files contain 235 more matched pieces that Ghidra did not list as functions, nearly all virtual functions of the demangler, of the type information classes and of libunwind.

## For part 3: library functions before 00152b3c

| Address | Name in the library | Source file | State |
|---|---|---|---|
| 0014e8ec | `std::__call_once(unsigned long volatile&, void*, void (*)(void*))` | call_once.cpp | library |
| 0014e9e8 | `std::__exception_guard_exceptions<std::__call_once(unsigned long volatile&, void*, void (*)(void*))::$_0>::~__exception_guard_exceptions[abi:ne180000]()` | call_once.cpp | library |
| 0014ea44 | `std::chrono::system_clock::now()` | chrono.cpp | library |
| 0014eabc | `std::chrono::steady_clock::now()` | chrono.cpp | library |
| 0014eb14 | `std::__shared_count::~__shared_count()` | memory.cpp | library |
| 0014eb1c | `std::__shared_weak_count::__release_weak()` | memory.cpp | library |
| 0014eb80 | `?` | ? | library |
| 0014ec08 | `?` | ? | library |
| 0014ec9c | `std::string::__assign_external(char const*, unsigned long)` | string.cpp | library |
| 0014edcc | `std::string::append(char const*, unsigned long)` | string.cpp | library |
| 0014ef54 | `std::string::find(char, unsigned long) const` | string.cpp | library |
| 0014efc4 | `std::string::compare(unsigned long, unsigned long, char const*) const` | string.cpp | library |
| 0014f070 | `?` | ? | library |
| 0014f0ac | `?` | ? | library |
| 0014f0e8 | `std::__do_message::message(int) const` | system_error.cpp | library |
| 0014f3d8 | `std::system_category()` | system_error.cpp | library |
| 0014f438 | `std::make_error_str(std::error_code const&, std::string)` | system_error.cpp | library |
| 0014f52c | `std::system_error::system_error(std::error_code, char const*)` | system_error.cpp | library |
| 0014f684 | `std::system_error::~system_error()` | system_error.cpp | library |
| 0014f6b0 | `std::__throw_system_error(int, char const*)` | system_error.cpp | library |
| 0014f6e0 | `std::__throw_system_error[abi:ne180000](std::error_code, char const*)` | system_error.cpp | library |
| 0014f748 | `?` | ? | library |
| 0014f774 | `?` | ? | library |
| 0014f7a0 | `std::error_category::~error_category()` | error_category.cpp | library |
| 0014f7a8 | `std::error_category::default_error_condition(int) const` | error_category.cpp | library |
| 0014f7bc | `std::error_category::equivalent(int, std::error_condition const&) const` | error_category.cpp | library |
| 0014f800 | `std::error_category::equivalent(std::error_code const&, int) const` | error_category.cpp | library |
| 0014f81c | `?` | ? | library |
| 0014f83c | `?` | ? | library |
| 0014f85c | `std::condition_variable::__do_timed_wait(std::unique_lock<std::mutex>&, std::chrono::time_point<std::chrono::system_clock, std::chrono::duration<long long, std::ratio<1l, 1000000000l>>>)` | condition_variable.cpp | library |
| 0014f8fc | `std::mutex::unlock()` | mutex.cpp | library |
| 0014f91c | `?` | ? | library |
| 0014f948 | `?` | ? | library |
| 0014f968 | `std::recursive_mutex::recursive_mutex()` | mutex.cpp | library |
| 0014fa30 | `std::recursive_mutex::~recursive_mutex()` | mutex.cpp | library |
| 0014fa50 | `std::recursive_mutex::lock()` | mutex.cpp | library |
| 0014fa7c | `std::recursive_mutex::unlock()` | mutex.cpp | library |
| 0014fa9c | `std::thread::~thread()` | thread.cpp | library |
| 0014fabc | `std::thread::detach()` | thread.cpp | library |
| 0014fb04 | `std::__thread_local_data()` | thread.cpp | library |
| 0014fb98 | `std::__thread_specific_ptr<std::__thread_struct>::__thread_specific_ptr()` | thread.cpp | library |
| 0014fbcc | `std::__thread_struct_imp::~__thread_struct_imp()` | thread.cpp | library |
| 0014fc98 | `std::__thread_struct::__thread_struct()` | thread.cpp | library |
| 0014fcd4 | `std::__thread_struct::~__thread_struct()` | thread.cpp | library |
| 0014fd18 | `std::__thread_specific_ptr<std::__thread_struct>::__at_thread_exit(void*)` | thread.cpp | library |
| 0014fd50 | `std::__assoc_sub_state::__make_ready()` | future.cpp | library |
| 0014fd94 | `__cxa_guard_acquire` | cxa_guard.cpp | library |
| 0014fec4 | `__cxa_guard_release` | cxa_guard.cpp | library |
| 0014ff6c | `__cxa_guard_abort` | cxa_guard.cpp | library |
| 00150008 | `__cxxabiv1::InitByteGlobalMutex<__cxxabiv1::LibcppMutex, __cxxabiv1::LibcppCondVar, __cxxabiv1::GlobalStatic<__cxxabiv1::LibcppMutex>::instance, __cxxabiv1::GlobalStatic<__cxxabiv1::LibcppCondVar>::instance, &__cxxabiv1::PlatformThreadID()>::LockGuard::~LockGuard()` | cxa_guard.cpp | library |
| 00150050 | `std::get_unexpected()` | cxa_handlers.cpp | library |
| 00150064 | `std::terminate()` | cxa_handlers.cpp | library |
| 001500a4 | `?` | ? | library |
| 001500b8 | `?` | ? | library |
| 001500e8 | `?` | ? | library |
| 001500fc | `demangling_terminate_handler()` | cxa_default_handlers.cpp | library |
| 00150270 | `demangle(char const*)::$_1::__invoke(char const*)` | cxa_default_handlers.cpp | library |
| 00150278 | `?` | ? | library |
| 0015029c | `?` | ? | library |
| 001502c0 | `?` | ? | library |
| 001502c8 | `?` | ? | library |
| 001502e0 | `?` | ? | library |
| 0015030c | `?` | ? | library |
| 0015031c | `?` | ? | library |
| 00150334 | `?` | ? | library |
| 00150360 | `?` | ? | library |
| 00150370 | `?` | ? | library |
| 001503dc | `?` | ? | library |
| 00150408 | `?` | ? | library |
| 00150414 | `?` | ? | library |
| 00150480 | `?` | ? | library |
| 001504ac | `?` | ? | library |
| 001504b8 | `?` | ? | library |
| 00150510 | `abort_message` | abort_message.cpp | library |
| 001506b0 | `__cxxabiv1::__class_type_info::can_catch(__cxxabiv1::__shim_type_info const*, void*&) const` | private_typeinfo.cpp | library |
| 00150770 | `__dynamic_cast` | private_typeinfo.cpp | library |
| 00150958 | `__cxxabiv1::__class_type_info::has_unambiguous_public_base(__cxxabiv1::__dynamic_cast_info*, void*, int) const` | private_typeinfo.cpp | library |
| 001509cc | `__cxxabiv1::__si_class_type_info::has_unambiguous_public_base(__cxxabiv1::__dynamic_cast_info*, void*, int) const` | private_typeinfo.cpp | library |
| 00150a4c | `__cxxabiv1::__vmi_class_type_info::has_unambiguous_public_base(__cxxabiv1::__dynamic_cast_info*, void*, int) const` | private_typeinfo.cpp | library |
| 001517cc | `?` | ? | library |
| 001517d4 | `__cxa_demangle` | cxa_demangle.cpp | library |
| 00151dcc | `AbstractManglingParser::~AbstractManglingParser()` | cxa_demangle.cpp | library |
| 00151e9c | `AbstractManglingParser::consumeIf(std::basic_string_view<char, std::char_traits<char>>)` | cxa_demangle.cpp | library |
| 00151f24 | `AbstractManglingParser::parseEncoding()` | cxa_demangle.cpp | library |
| 001529fc | `AbstractManglingParser::parseNumber(bool)` | cxa_demangle.cpp | library |
| 00152a88 | `Node* AbstractManglingParser::make<SpecialName, char const (&) [34], Node*&>(char const (&) [34], Node*&)` | cxa_demangle.cpp | library |

`?`: short function that matches several symbols of the archives with the same code; library code in every case.

## Open questions

- `nReach`: the axes of the last two values (`turnA`, `turnB`). `GameView` always passes 0. The native side (0014a340) adds them to the two values at 0017c558 + 8 * hand, limit +-1.4.
